
public boolean updateInningsScore(int matchId, int innings,
        int runs, boolean wicket) {

    if (innings != 1 && innings != 2) {
        System.out.println("Invalid innings number!");
        return false;
    }

    String sql;

    if (innings == 1) {

        sql = "UPDATE matches SET "
            + "team1_score = team1_score + ?, "
            + "team1_wickets = team1_wickets + ? "
            + "WHERE id = ? AND status = 'LIVE' "
            + "AND team1_wickets < 10";

    } else {

        sql = "UPDATE matches SET "
            + "team2_score = team2_score + ?, "
            + "team2_wickets = team2_wickets + ? "
            + "WHERE id = ? AND status = 'LIVE' "
            + "AND team2_wickets < 10";
    }

    try (Connection con = DBConnection.getConnection()) {

        if (con == null) {
            System.out.println("Database connection failed!");
            return false;
        }

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, runs);
            ps.setInt(2, wicket ? 1 : 0);
            ps.setInt(3, matchId);

            int result = ps.executeUpdate();

            if (result > 0) {
                System.out.println(
                    "Innings " + innings + " scoreboard updated!"
                );
                return true;
            }

            System.out.println(
                "Score update rejected: match completed or innings reached 10 wickets."
            );

            return false;
        }

    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}
