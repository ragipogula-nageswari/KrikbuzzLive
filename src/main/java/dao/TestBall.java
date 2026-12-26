
package dao;

public class TestBall {

    public static void main(String[] args) {

        BallDAO dao = new BallDAO();

        dao.saveBall(
            1,          // Match ID
            1,          // First innings
            0,          // Over 0
            1,          // Ball 1
            4,          // Runs
            false,      // No wicket
            "Beautiful boundary!"
        );
    }
}
