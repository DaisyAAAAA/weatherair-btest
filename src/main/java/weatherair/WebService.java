package weatherair;

import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import weatherair.pojo.WeatherVO;
import weatherair.pojo.dailyData;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.zip.GZIPInputStream;

@Service
public class WebService {

    public WeatherVO getWeather() {
        WeatherVO weatherVO=new WeatherVO();
        try {
            String[] res=getGeo();
            String city=res[0];
            String latitude=res[1];
            String longitude=res[2];
            String token=JWTtool.getToken();
            HttpClient client=HttpClient.newHttpClient();
            ObjectMapper mapper = new ObjectMapper();
            JsonNode rootNode = getJsonNode("https://qe5ctvymup.re.qweatherapi.com/v7/weather/now?location="+longitude+","+latitude,token, client, mapper);
            JsonNode nowNode = rootNode.path("now");
            if (!nowNode.isMissingNode()) {
                // 显式注入外部传入的城市名称
                weatherVO.setCityName(city);

                // 穿透 now 节点提取对应标量并赋值
                weatherVO.setObsTime(nowNode.path("obsTime").asText());
                weatherVO.setTemp(nowNode.path("temp").asText());
                weatherVO.setFeelsLike(nowNode.path("feelsLike").asText());
                weatherVO.setText(nowNode.path("text").asText());
                weatherVO.setPressure(nowNode.path("pressure").asText());
                weatherVO.setWindDir(nowNode.path("windDir").asText());
                weatherVO.setWindScale(nowNode.path("windScale").asText());
                weatherVO.setHumidity(nowNode.path("humidity").asText());
                weatherVO.setVis(nowNode.path("vis").asText());
            }
            rootNode=getJsonNode("https://qe5ctvymup.re.qweatherapi.com/airquality/v1/current/"+latitude+"/"+longitude,token, client, mapper);
            // 1. 定点提取 AQI 指数概览信息 (锚定数组首元素)
            JsonNode firstIndex = rootNode.path("indexes").get(0);
            if (firstIndex != null) {
                weatherVO.setAqi(firstIndex.path("aqiDisplay").asText());
                weatherVO.setLevel(firstIndex.path("level").asText());
                weatherVO.setCategory(firstIndex.path("category").asText());
            }

            // 2. 流式遍历污染物列表执行条件分支匹配
            JsonNode pollutants = rootNode.path("pollutants");
            if (pollutants.isArray()) {
                for (JsonNode p : pollutants) {
                    String code = p.path("code").asText();
                    String value = p.path("concentration").path("value").asText();

                    // 基于接口定义的 Code 标识符精确命中 VO 目标属性
                    switch (code) {
                        case "pm2p5": weatherVO.setPM25(value); break;
                        case "pm10":  weatherVO.setPM10(value); break;
                        case "no2":   weatherVO.setNo2(value);   break;
                        case "o3":    weatherVO.setO3(value);    break;
                        case "so2":   weatherVO.setSo2(value);   break;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return weatherVO;
    }

    public dailyData getDailydata() {
        dailyData dailyData=new dailyData();
        List<String> dates=new ArrayList<>();
        List<String> maxTemps=new ArrayList<>();
        List<String> minTemps=new ArrayList<>();
        List<String> humidity=new ArrayList<>();
        try {
            String[] res=getGeo();
            HttpClient client = HttpClient.newHttpClient();
            String token=JWTtool.getToken();
            JsonNode rootNode = getJsonNode("https://qe5ctvymup.re.qweatherapi.com/v7/weather/7d?location="+res[2]+","+res[1],token,client,new ObjectMapper());
            JsonNode daily=rootNode.path("daily");
            if(daily.isArray()){
                for (JsonNode d : daily) {
                    dates.add(d.path("fxDate").asText());
                    maxTemps.add(d.path("tempMax").asText());
                    minTemps.add(d.path("tempMin").asText());
                    humidity.add(d.path("humidity").asText());
                }
            }
            dailyData.setDates(dates);
            dailyData.setMaxTemps(maxTemps);
            dailyData.setMinTemps(minTemps);
            dailyData.setHumidity(humidity);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return dailyData;
    }

    private static JsonNode getJsonNode(String url, String token, HttpClient client, ObjectMapper mapper) throws IOException, InterruptedException {
        HttpRequest request=HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Authorization", token)
                .GET()
                .build();
        HttpResponse<InputStream> response = client.send(request, HttpResponse.BodyHandlers.ofInputStream());
        InputStream responseStream = response.body();
        // 挂载GZIP解密驱动器执行透明化流式解压
        responseStream = new GZIPInputStream(responseStream);
        // 将解压后的字符流重构成标准字符串载荷
        BufferedReader reader = new BufferedReader(new InputStreamReader(responseStream, StandardCharsets.UTF_8));
        String body = reader.lines().collect(Collectors.joining("\n"));
        return mapper.readTree(body);
    }

    private static String[] getGeo() throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://apis.uctb.cn/api/high"))
                .GET()
                .build();
        HttpResponse<String> response=client.send(request, HttpResponse.BodyHandlers.ofString());
        String body=response.body();
        ObjectMapper mapper = new ObjectMapper();
        JsonNode rootNode = mapper.readTree(body);
        String city = rootNode.path("data").path("detail").asText();
        String latitude = rootNode.path("data").path("location").path("lat").asText();
        String longitude = rootNode.path("data").path("location").path("lng").asText();
        return new String[]{city,latitude,longitude};
    }
}
