package util;

import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.EmptyDisposable;

import javax.swing.*;
import java.util.concurrent.TimeUnit;

/**
 * Scheduler для работы в EDT (Event Dispatch Thread) Swing
 */
public class SwingScheduler extends Scheduler {

    private static final SwingScheduler INSTANCE = new SwingScheduler();

    private SwingScheduler() {
        // Singleton
    }

    public static Scheduler getInstance() {
        return INSTANCE;
    }

    @Override
    public Worker createWorker() {
        return new SwingWorker();
    }

    private static class SwingWorker extends Worker {
        private volatile boolean disposed;

        @Override
        public Disposable schedule(Runnable run, long delay, TimeUnit unit) {
            if (disposed) {
                return EmptyDisposable.INSTANCE;  // ← ИЗМЕНЕНО
            }

            final Runnable decoratedRun = () -> {
                if (!disposed) {
                    try {
                        run.run();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            };

            if (delay <= 0) {
                // Немедленное выполнение в EDT
                if (SwingUtilities.isEventDispatchThread()) {
                    decoratedRun.run();
                } else {
                    SwingUtilities.invokeLater(decoratedRun);
                }
                return new SimpleDisposable();  // ← ИЗМЕНЕНО
            } else {
                // Выполнение с задержкой
                Timer timer = new Timer((int) unit.toMillis(delay), e -> {
                    decoratedRun.run();
                });
                timer.setRepeats(false);
                timer.start();

                return new TimerDisposable(timer);  // ← ИЗМЕНЕНО
            }
        }

        @Override
        public void dispose() {
            disposed = true;
        }

        @Override
        public boolean isDisposed() {
            return disposed;
        }
    }

    // Простая реализация Disposable
    private static class SimpleDisposable implements Disposable {
        private volatile boolean disposed;

        @Override
        public void dispose() {
            disposed = true;
        }

        @Override
        public boolean isDisposed() {
            return disposed;
        }
    }

    // Disposable для Timer
    private static class TimerDisposable implements Disposable {
        private final Timer timer;
        private volatile boolean disposed;

        TimerDisposable(Timer timer) {
            this.timer = timer;
        }

        @Override
        public void dispose() {
            if (!disposed) {
                disposed = true;
                timer.stop();
            }
        }

        @Override
        public boolean isDisposed() {
            return disposed;
        }
    }
}
