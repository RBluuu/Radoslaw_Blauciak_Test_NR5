package zadanienr3;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;

public class Main {
    public static void main(String[] args) {

        CountDownLatch latch = new CountDownLatch(1);
        AtomicBoolean fourthStarted = new AtomicBoolean(false);

        Runnable onFinish = () -> {
            if (!fourthStarted.getAndSet(true)) {
                latch.countDown();
            }
        };

        PrinterThread t1 = new PrinterThread('A', 10, 100, onFinish);
        PrinterThread t2 = new PrinterThread('B', 8, 150, onFinish);
        PrinterThread t3 = new PrinterThread('C', 12, 80, onFinish);
        PrinterThread t4 = new PrinterThread('D', 5, 200, null);

        t1.start();
        t2.start();
        t3.start();

        try {
            latch.await();
            t4.start();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
