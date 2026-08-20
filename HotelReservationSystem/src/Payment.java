/*
 * Payment is only SIMULATED here.
 * No real payment gateway is connected, we just generate a transaction id
 * and show a small waiting message so it feels like a real checkout.
 */
public class Payment {

    private String paymentId;
    private double amount;
    private String mode;
    private boolean paid;

    public Payment(double amount, String mode) {
        this.paymentId = "TXN" + (System.currentTimeMillis() % 1000000L);
        this.amount = amount;
        this.mode = mode;
        this.paid = false;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public boolean isPaid() {
        return paid;
    }

    public boolean process() {
        System.out.print("  Connecting to payment gateway");
        for (int i = 0; i < 3; i++) {
            try {
                Thread.sleep(400);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            System.out.print(" .");
        }
        System.out.println();

        paid = true;
        System.out.printf("  Rs. %.2f received through %s.%n", amount, mode);
        System.out.println("  Transaction ID : " + paymentId);
        return paid;
    }
}
