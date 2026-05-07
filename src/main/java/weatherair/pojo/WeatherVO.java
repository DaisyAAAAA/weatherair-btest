package weatherair.pojo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class WeatherVO implements Serializable {
    //weather
    String cityName;
    String obsTime;
    String temp;
    String feelsLike;
    String text;
    String pressure;
    String windDir;
    String windScale;
    String humidity;
    String vis;
    //air
    String aqi;
    String level;
    String Category;
    String PM25;
    String PM10;
    String no2;
    String o3;
    String so2;
}
