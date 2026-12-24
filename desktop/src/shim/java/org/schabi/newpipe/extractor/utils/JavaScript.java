package org.schabi.newpipe.extractor.utils;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import org.graalvm.polyglot.Context;
import org.graalvm.polyglot.Engine;
import org.graalvm.polyglot.Source;
import org.graalvm.polyglot.Value;

/**
 * NewPipe's runner for YouTube's player code (the signature and throttling
 * functions), on GraalJS instead of NewPipe's Rhino. GraalJS keeps up with
 * current JavaScript, which YouTube's player code moves to faster than Rhino
 * can parse it. Rhino, as NewPipe uses it, stays as the fallback should
 * GraalJS fail. The desktop build leaves NewPipe's own copy of this class
 * out of its jar (see desktop/build.gradle.kts).
 *
 * The GraalJS Engine is created lazily and closed after two minutes of idle
 * time so its Metaspace and native memory are not pinned for the whole session.
 */
public final class JavaScript {
    private static final long IDLE_CLOSE_SECONDS = 120L;
    private static final Object LOCK = new Object();
    private static final ScheduledExecutorService CLEANER = Executors.newSingleThreadScheduledExecutor(r -> {
        final Thread t = new Thread(r, "js-engine-reaper");
        t.setDaemon(true);
        return t;
    });
    private static Engine engine;
    private static ScheduledFuture<?> pendingClose;
    private static int activeContexts;

    private JavaScript() {
    }

    private static Engine acquireEngine() {
        synchronized (LOCK) {
            if (pendingClose != null) {
                pendingClose.cancel(false);
                pendingClose = null;
            }
            if (engine == null) {
                engine = Engine.newBuilder("js")
                        // No JIT on a stock JDK; the interpreter is plenty for a few short functions.
                        .option("engine.WarnInterpreterOnly", "false")
                        .build();
            }
            activeContexts++;
            return engine;
        }
    }

    private static void releaseEngine() {
        synchronized (LOCK) {
            activeContexts = Math.max(0, activeContexts - 1);
            if (activeContexts == 0 && engine != null) {
                if (pendingClose != null) {
                    pendingClose.cancel(false);
                }
                pendingClose = CLEANER.schedule(() -> {
                    synchronized (LOCK) {
                        if (activeContexts == 0 && engine != null) {
                            final Engine toClose = engine;
                            engine = null;
                            pendingClose = null;
                            try {
                                toClose.close();
                            } catch (final RuntimeException ignored) {
                            }
                        }
                    }
                }, IDLE_CLOSE_SECONDS, TimeUnit.SECONDS);
            }
        }
    }

    private static Context context(final Engine eng) {
        return Context.newBuilder("js").engine(eng).allowAllAccess(false).build();
    }

    public static void compileOrThrow(final String function) {
        final Engine eng = acquireEngine();
        try (Context cx = context(eng)) {
            cx.parse(Source.create("js", function));
            return;
        } catch (final RuntimeException graal) {
            // Rhino's verdict decides: it is what NewPipe expects here.
            rhinoCompile(function);
        } finally {
            releaseEngine();
        }
    }

    public static String run(final String function, final String functionName, final String... parameters) {
        final Engine eng = acquireEngine();
        try (Context cx = context(eng)) {
            cx.eval("js", function);
            final Value f = cx.getBindings("js").getMember(functionName);
            final Value result = f.execute((Object[]) parameters);
            return result.isString() ? result.asString() : result.toString();
        } catch (final RuntimeException graal) {
            return rhinoRun(function, functionName, parameters);
        } finally {
            releaseEngine();
        }
    }

    private static void rhinoCompile(final String function) {
        try (org.mozilla.javascript.Context cx = org.mozilla.javascript.Context.enter()) {
            cx.setInterpretedMode(true);
            cx.compileString(function, "", 1, null);
        }
    }

    private static String rhinoRun(final String function, final String functionName, final String... parameters) {
        try (org.mozilla.javascript.Context cx = org.mozilla.javascript.Context.enter()) {
            cx.setInterpretedMode(true);
            final org.mozilla.javascript.ScriptableObject scope = cx.initSafeStandardObjects();
            cx.evaluateString(scope, function, functionName, 1, null);
            final org.mozilla.javascript.Function f = (org.mozilla.javascript.Function) scope.get(functionName, scope);
            return f.call(cx, scope, scope, parameters).toString();
        }
    }
}
