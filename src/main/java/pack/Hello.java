package pack;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class Hello {
    @GetMapping("/")
    public String home() {
        //System.out.println("02");
        return "home";
    }
}

@Component
class RecvString{
    @KafkaListener(topics = "topic01", groupId ="group01")
    public void consumer(String message){
        System.out.println(message);
    }
}

@Component
class RecvPerson{
    @KafkaListener(topics = "topic02", groupId ="group01")
    public void consumer(Person p){
        System.out.println(p.getName() + ":" + p.getAge());
    }
}

@Component
class RecvOrder{
    @Autowired
    private KafkaTemplate<String, String> paymentT;

    @KafkaListener(
            topics = "order-topic",
            groupId = "payment-group"
    )
    public void consumer(OrderRequest o){
        System.out.println(o.getOrderId());
        System.out.println(o.getItem());
        System.out.println(o.getPrice());
        //  case1: 주문 -> 즉시 결재 >> 성공 / 실패
        //  case2: 주문 -> 지연 결재 >> 성공 / 실패

        // 즉시 결재 성공했다 가정
        paymentT.send(
                "payment-topic",
                "",
                o.getOrderId() + "님의 결제가 완료됐음"
        );
        System.out.println("결재완료");
    }
}

