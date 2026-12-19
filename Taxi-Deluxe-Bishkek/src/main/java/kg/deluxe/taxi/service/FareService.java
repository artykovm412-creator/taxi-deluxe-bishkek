package kg.deluxe.taxi.service;
public final class FareService {
 private FareService(){}
 public static double calculate(double base,double perKm,double perMinute,double minimum,double distanceKm,double minutes,double classMultiplier,double demand){
  double raw=(base+perKm*Math.max(0,distanceKm)+perMinute*Math.max(0,minutes))*Math.max(0.1,classMultiplier)*Math.max(0.5,demand);
  return Math.round(Math.max(minimum,raw));
 }
}
