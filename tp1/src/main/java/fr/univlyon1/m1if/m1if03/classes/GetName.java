package fr.univlyon1.m1if.m1if03.classes;

public class GetName {

    private User user;

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getName(){
        return user.getName();
    }
}
