package kg.deluxe.taxi.service;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class FareServiceTest {
 @Test void appliesMinimumAndDemand(){assertEquals(100,FareService.calculate(80,18,2,100,0,0,1,1));assertEquals(440,FareService.calculate(100,20,2,100,5,10,1,2));}
}
