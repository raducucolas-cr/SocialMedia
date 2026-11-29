package Domain;

public class UtilizatorValidator implements Validator<Utilizator> {
    @Override
    public void validate(Utilizator entity) throws ValidationException{
        StringBuilder errors=new StringBuilder();
        if(entity.getFirstName()==null || entity.getFirstName().trim().isEmpty()){
            errors.append("Prenumele nu poate fi null");
        }
        else if(!entity.getFirstName().matches("[a-zA-Z\\- ]+")){
            errors.append("Prenumele trebuie sa contina doar litere");
        }
        if(entity.getLastName()==null || entity.getLastName().trim().isEmpty()){
            errors.append("Numele de familie nu poate fi null");
        }
        else if(!entity.getLastName().matches("[a-zA-Z\\- ]+")){
            errors.append("Numele trebuie sa contina doar litere");
        }

        if(errors.length()>0){
            throw new ValidationException(errors.toString().trim());
        }
    }
}
