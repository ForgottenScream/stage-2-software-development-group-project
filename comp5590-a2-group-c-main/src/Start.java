package src;

public class Start {

    public static void main(String[] args) {
        Database db = new Database();
        db.setUpDB();
        Login login_page = new Login();
        login_page.display();

    }
}
