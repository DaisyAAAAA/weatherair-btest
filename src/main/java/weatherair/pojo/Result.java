package weatherair.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Result implements Serializable {
    private Integer code; //编码：1成功，0和其它数字为失败
    private String msg; //错误信息
    private Object data;

    public static Result ok(){
        return new Result(200, "success", null);
    }
    public static Result ok(Object data){
        return new Result(200, "success", data);
    }
}
