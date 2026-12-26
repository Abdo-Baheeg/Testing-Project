//Iteration 0 (nothing inplemented yet)
// STUB (TDD Red phase): the class exists and compiles, but does nothing yet.
//public class CreditScoreService {
//
//    public boolean evaluate(int creditScore, double amount, String accountStatus) {
//        throw new UnsupportedOperationException("Not implemented yet");
//    }
//
//    public String getLastMessage() {
//        return null;
//    }
//}

//iteration 1
//public class CreditScoreService {
//
//    public boolean evaluate(int creditScore, double amount, String accountStatus) {
//        if (accountStatus.equals("Closed") || accountStatus.equals("Suspended")) {
//            return false;
//        }
//        throw new UnsupportedOperationException("Not implemented yet");
//    }
//
//    public String getLastMessage() {
//        return null;
//    }
//}

//iteration 2
//public class CreditScoreService {
//
//    public boolean evaluate(int creditScore, double amount, String accountStatus) {
//        if (accountStatus.equals("Closed") || accountStatus.equals("Suspended")) {
//            return false;
//        }
//        if (creditScore < 300 || creditScore > 850) {
//            throw new IllegalArgumentException("Invalid credit score. Score must be between 300 and 850.");
//        }
//        throw new UnsupportedOperationException("Not implemented yet");
//    }
//
//    public String getLastMessage() {
//        return null;
//    }
//}

//iteration 3
//public class CreditScoreService {
//
//    private String lastMessage = "";
//
//    public boolean evaluate(int creditScore, double amount, String accountStatus) {
//        lastMessage = "";
//        if (accountStatus.equals("Closed") || accountStatus.equals("Suspended")) {
//            return false;
//        }
//        if (creditScore < 300 || creditScore > 850) {
//            throw new IllegalArgumentException("Invalid credit score. Score must be between 300 and 850.");
//        }
//        if (amount > 500.0 && creditScore < 600) {
//            lastMessage = "Transaction denied: Credit score below 600 threshold for high-value requests.";
//            return false;
//        }
//        return true;
//    }
//
//    public String getLastMessage() {
//        return lastMessage;
//    }
//}

//refactor
public class CreditScoreService {

    private static final int MIN_SCORE = 300;
    private static final int MAX_SCORE = 850;
    private static final int MIN_SCORE_FOR_HIGH_VALUE = 600;
    private static final double HIGH_VALUE_AMOUNT = 500.0;

    private static final String RANGE_MESSAGE =
            "Invalid credit score. Score must be between " + MIN_SCORE + " and " + MAX_SCORE + ".";
    private static final String DENIED_MESSAGE =
            "Transaction denied: Credit score below " + MIN_SCORE_FOR_HIGH_VALUE
                    + " threshold for high-value requests.";

    private String lastMessage = "";

    public boolean evaluate(int creditScore, double amount, String accountStatus) {
        lastMessage = "";
        if (accountStatus.equals("Closed") || accountStatus.equals("Suspended")) {
            return false;
        }
        if (creditScore < MIN_SCORE || creditScore > MAX_SCORE) {
            throw new IllegalArgumentException(RANGE_MESSAGE);
        }
        if (amount > HIGH_VALUE_AMOUNT && creditScore < MIN_SCORE_FOR_HIGH_VALUE) {
            lastMessage = DENIED_MESSAGE;
            return false;
        }
        return true;
    }

    public String getLastMessage() {
        return lastMessage;
    }
}
