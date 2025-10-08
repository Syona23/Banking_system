import java.sql.Timestamp;

public class Transaction {
    int id;
    int userId;
    String type;
    double amount;
    Timestamp date;

    public Transaction(int id, int userId, String type, double amount, Timestamp date) {
        this.id = id;
        this.userId = userId;
        this.type = type;
        this.amount = amount;
        this.date = date;
    }

    public Timestamp getDate() {
        return date;
    }

    public String getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }
}

