package mydao.SpringPractice.threads.threadlocal;

public class UserContext {
    private String userName;

    public UserContext(String userName) {
        this.userName = userName;
    }

    public String printUsername(){
        return userName;
    }
}
