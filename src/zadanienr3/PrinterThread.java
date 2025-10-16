package zadanienr3;

public class PrinterThread extends Thread{
    private final char letter;
    private final int amount;
    private final long interval;
    private final Runnable onFinish;

    public PrinterThread(char letter, int amount, int interval, Runnable onFinish) {
        this.letter = letter;
        this.amount = amount;
        this.interval = interval;
        this.onFinish = onFinish;
    }

    public char getLetter() {
        return letter;
    }

    public int getAmount() {
        return amount;
    }

    public long getInterval() {
        return interval;
    }

    public Runnable getOnFinish() {
        return onFinish;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < amount; i++) {
                System.out.print(letter);
                Thread.sleep(interval);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            System.out.println("\nThread " + letter + " finished.");
            if (onFinish != null) {
                onFinish.run();
            }
        }
    }

    @Override
    public String toString() {
        return "PrinterThread{" +
                "letter=" + letter +
                ", amount=" + amount +
                ", interval=" + interval +
                ", onFinish=" + onFinish +
                '}';
    }
}
