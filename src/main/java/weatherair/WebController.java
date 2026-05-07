package weatherair;

import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import weatherair.pojo.Result;
import weatherair.pojo.WeatherVO;
import weatherair.pojo.dailyData;

@RestController
@RequestMapping("/api")
public class WebController {

    @Resource
    private WebService webService;

    @GetMapping("/weather")
    public Result getWeather(){
        WeatherVO weatherVO = webService.getWeather();
        System.out.println(weatherVO);
        return Result.ok(weatherVO);
    }

    @GetMapping("/dailyArr")
    public Result getDailyArr(){
        dailyData dailyData = webService.getDailydata();
        return Result.ok(dailyData);
    }
}
