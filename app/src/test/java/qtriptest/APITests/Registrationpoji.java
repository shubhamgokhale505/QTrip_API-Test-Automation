package qtriptest.APITests;

public class Registrationpoji {

    private String email;
    private String password;
    private String confirmpassword;

    public void setemail(String email) {
        this.email = email;

    }

    public String getemail() {
        return email;
    }

    public void setpassword(String password){
        this.password = password;

    }

    public String getpassword() {
        return password;

    }

    public void setconfirmpassword(String password) {
        this.confirmpassword = password;
    }

    public String getconfirmpassword() {
        return confirmpassword;
    }



}
