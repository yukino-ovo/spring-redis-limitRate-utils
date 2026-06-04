package common_tools_utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.List;
import java.util.Map;

@Slf4j
public class Jackson_util {
    private static final ObjectMapper OBJECT_MAPPER=new ObjectMapper();
    //静态内部类补充对象的特性。
    static {
        //1.适配java8的时间特性。也就是不加的话，涉及时间类型可能会报错。
        // 关于registerModule的原理，因为jackson默认只会转换普通的对象，所以需要配置一些序列化和反序列化的规则。
        OBJECT_MAPPER.registerModule(new JavaTimeModule());
        //2.遇到未知的字段不会报错。也就是多余的字段自动忽略.
        OBJECT_MAPPER.configure(DeserializationFeature.FAIL_ON_IGNORED_PROPERTIES,false);
    }
    //TODO：对象转成json。
    public static String toJson(Object obj){
        if(obj==null){
            return null;
        }
        try {
            return OBJECT_MAPPER.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            log.error("error");
            return null;
        }
    }
    //TODO:json->单个对象。
    //老套路，必须加《T》作为标识
    public static <T> T toBean(String json, Class<T>clazz){
        if(json==null || json.isEmpty()){
            return null;
        }
        try {
            return OBJECT_MAPPER.readValue(json,clazz);
        } catch (JsonProcessingException e) {
            log.error("error");
            return null;
        }
    }
    //TODO:json->MAP<K,V>
    public static <K,V> Map<K,V> toMap(String json){
        if(json==null || json.isEmpty()){
            return null;
        }
        try {
            //new typeReference的意义，主要是因为jvm有泛型擦除，当实际运行的时候，jvm开始不知道你想要传递什么了
            //所以这个type就是放在这里，让object通过反射获取，然后直接实现。
            return OBJECT_MAPPER.readValue(json, new TypeReference<Map<K, V>>() {});
        } catch (JsonProcessingException e) {
            log.error("error");
            return null;
        }
    }
    //TODO:json->list
    public static <T> List<T> toList(String json){
        if(json==null || json.isEmpty()){
            return null;
        }
        try {
            return OBJECT_MAPPER.readValue(json, new TypeReference<List<T>>() {});
        } catch (JsonProcessingException e) {
            log.error("error");
            return null;
        }
    }
    //TODO:复杂的转换。
    //具体的使用场景，比如自定义的类，双层嵌套的集合，object没法直接转换，得靠你用type来标识。
    public static <T> T tiGeneric(String json,TypeReference<T> type)  {
        if(json==null || json.isEmpty())return null;
        try {
            return OBJECT_MAPPER.readValue(json,type);
        } catch (JsonProcessingException e) {
            log.error("error");
            return null;
        }
    }
}
