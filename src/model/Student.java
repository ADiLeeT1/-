package model;

public class Student extends User {

    public Student(int id, String name, String login, String password) {
        super(id, name, login, password);
    }

    @Override
    public String getRole() {
        return "Студент";
    }

    @Override
    public String getRoleCode() {
        return UserFactory.STUDENT;
    }

    @Override
    public int getMaxLoanLimit() {
        return 3;
    }
}
