package kz.travel.ui;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import java.awt.Component;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

// Выполняет долгую работу в отдельном потоке, чтобы окно не зависало
public class BackgroundTask<T> extends SwingWorker<T, Void> {
    private final Component parent;
    private final Callable<T> work;
    private final Consumer<T> onSuccess;

    public BackgroundTask(Component parent, Callable<T> work, Consumer<T> onSuccess) {
        this.parent = parent;
        this.work = work;
        this.onSuccess = onSuccess;
    }

    // Этот метод работает в фоновом потоке
    @Override
    protected T doInBackground() throws Exception {
        return work.call();
    }

    // Этот метод вызывается уже в потоке интерфейса
    @Override
    protected void done() {
        try {
            onSuccess.accept(get());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (ExecutionException e) {
            JOptionPane.showMessageDialog(parent, e.getCause().getMessage(),
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }
}
