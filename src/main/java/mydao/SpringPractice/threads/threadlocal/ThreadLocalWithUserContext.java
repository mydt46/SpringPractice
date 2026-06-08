package mydao.SpringPractice.threads.threadlocal;

public class ThreadLocalWithUserContext implements Runnable{
    private static ThreadLocal<UserContext> userContext = new ThreadLocal<>();
    private Integer userId;

    @Override
    public void run() {
        String userName = "username for " + userId;
        userContext.set(new UserContext(userName));
        System.out.println("thread context for given userId: " + userId + " is: " + userContext.get().printUsername());
    }

    public ThreadLocalWithUserContext(Integer userId) {
        this.userId = userId;
    }
}
