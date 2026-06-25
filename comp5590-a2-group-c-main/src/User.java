package src;
public class User {
    private String username;
    private String password;

    public User (String username, String password) {
        this.username = username;
        this.password = password;
    }

    //The following getters and setters ensure that individual fields of the user's details can be changed
    //without having to change or rewrite every other detail in the form.

    public String getUsername() {return username;}

    public void setUsername(String username) {this.username = username;}

    public void setPassword(String password) {this.password = password;}
}