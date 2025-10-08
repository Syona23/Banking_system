public class User {
    int id;
    String name;
    String email;
    String password;
    String birthDate;     // Format: YYYY-MM-DD
    String address;
    String phoneNumber;
    String gender;

    long accountNumber;
    double balance;

    public User(int id, String name, String email, String password,
                String birthDate, String address, String phoneNumber, String gender, long accountNumber, double balance) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.birthDate = birthDate;
        this.address = address;
        this.phoneNumber = phoneNumber;
        this.gender = gender;
        this.accountNumber = accountNumber;
        this.balance = balance;
    }

    public String getPassword() {
        return password;
    }

}
