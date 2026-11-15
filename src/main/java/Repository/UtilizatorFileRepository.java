package Repository;
import Domain.Utilizator;
import Domain.Validator;
public class UtilizatorFileRepository extends AbstractFileRepository<Long,Utilizator> {
    public UtilizatorFileRepository(String filename,Validator<Utilizator> validator){
        super(filename,validator);
    }
    @Override
    protected Utilizator extractEntity(String line){
        String[]tokens=line.split(";",-1);
        Long id=Long.parseLong(tokens[0].trim());
        String firstName=tokens[1].trim();
        String lastName=tokens[2].trim();
        Utilizator u= new Utilizator(firstName,lastName);
        u.setId(Long.parseLong(tokens[0]));
        return u;
    }
    @Override
    protected String createEntityAsString(Utilizator entity){
        return entity.getId()+";"+entity.getFirstName()+";"+entity.getLastName();
    }
}
