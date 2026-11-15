package Domain;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
public class Utilizator extends Entity<Long>{
    private String firstName;
    private String lastName;
    private final List<Utilizator> friends=new ArrayList<>();

    public Utilizator(String firstName,String lastName){
        this.firstName=firstName;
        this.lastName=lastName;

    }
    public String getFirstName(){
        return firstName;

    }
    public void setFirstName(String firstName){
        this.firstName=firstName;
    }
    public String getLastName(){
        return lastName;
    }
    public void setLastName(String lastName){
        this.lastName=lastName;
    }
    public List<Utilizator> getFriends(){
        return friends;
    }
    public void addFriend(Utilizator friend){
        if(!friends.contains(friend)){
            friends.add(friend);
        }
    }
    public void removeFriend(Utilizator u){
        if(friends.contains(u)){
            friends.remove(u);
        }
    }
    @Override
    public boolean equals(Object o){
        if(this==o){
            return true;
        }
        if(!(o instanceof Utilizator that)) return false;
        return Objects.equals(getId(),that.getId());
    }
    @Override
    public int hashCode(){
        return Objects.hash(getId());
    }
    @Override
    public String toString(){
        return "Utilizator{"+"id "+getId()+", first name='"+firstName+'\''+",last name='"+ lastName+ '\''+'}';
    }
}
