package weatherair.pojo;

import lombok.Data;

import java.util.List;

@Data
public class dailyData {
    List<String> dates;
    List<String> maxTemps;
    List<String> minTemps;
    List<String> humidity;
}
