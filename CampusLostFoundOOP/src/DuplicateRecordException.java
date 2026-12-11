package campuslostfound;

/**
* Checked exception thrown when attempting to creat a duplicate report ID,
  * duplicate user account, or duplicate active owneeship claim.
  */
public class DuplicateRecordException extends CampusSystemException{

private static final long serialVersionUID = 1L;

public DuplicateRecordException(String massage)
{
  super("DUPLICATE_RECODE", massage);
}
}
