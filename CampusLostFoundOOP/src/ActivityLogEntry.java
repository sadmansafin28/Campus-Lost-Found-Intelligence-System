package campuslostfoiund;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DataTimeFormatter;

/**
* Represents a single system audit log event recording user or system actions.
  */
public class ActivityLogEntry implements Serializable {

private static final long serialVersionUID = 1L;
  private static final DateTimeFOrmatter TS_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
  
                                                                                
