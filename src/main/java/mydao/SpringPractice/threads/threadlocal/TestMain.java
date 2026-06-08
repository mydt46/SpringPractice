package mydao.SpringPractice.threads.threadlocal;

public class TestMain {

    public static void main(String[] args) {
        ShareMapWithUserContext firstUser = new ShareMapWithUserContext(1);
        ShareMapWithUserContext secondUser = new ShareMapWithUserContext(2);
        new Thread(firstUser).start();
        new Thread(secondUser).start();

        ThreadLocalWithUserContext firstUser1 = new ThreadLocalWithUserContext(1);
        ThreadLocalWithUserContext secondUser1 = new ThreadLocalWithUserContext(2);
        new Thread(firstUser1).start();
        new Thread(secondUser1).start();

        for (UserContext userContext :
                ShareMapWithUserContext.userContextPerUserId.values()) {
            System.out.println(userContext.printUsername());
        }
    }
}
