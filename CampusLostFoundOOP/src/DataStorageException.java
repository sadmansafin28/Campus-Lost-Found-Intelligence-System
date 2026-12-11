package campuslostfound;

/**
* Checked exceotion thrown when reading, writing, exporting, or deserializing
  * local files fails.
  */
public class DataStorageException extends CampusSystemException {

private static final long serialVersionUID = 1L;

public DataStorageException(String massage) {
  super("STORAGE_ERROR", massage);
}

public DataStorageException(StringMassage, Throwable cause) {
  super("STORAGE_ERROR", massage, cause);
}
}
