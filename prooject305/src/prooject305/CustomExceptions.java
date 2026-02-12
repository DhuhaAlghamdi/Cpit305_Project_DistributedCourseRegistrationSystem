package prooject305;

/**
 *
 * @author dhuha
 */
public class CustomExceptions {

    public static class CourseAlreadyRegisteredException extends Exception {
        public CourseAlreadyRegisteredException(String message) {
            super(message);
        }
    }

    public static class MaxCreditHoursExceededException extends Exception {
        public MaxCreditHoursExceededException(String message) {
            super(message);
        }
    }

    public static class CourseNotFoundException extends Exception {
        public CourseNotFoundException(String message) {
            super(message);
        }
    }
}