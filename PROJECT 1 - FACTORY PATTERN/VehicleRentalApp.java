

interface Vehicle {
    void rent();
}


class Car implements Vehicle {
    public void rent() {
        System.out.println("Car rented ");
    }
}

class Bike implements Vehicle {
    public void rent() {
        System.out.println("Bike rented ");
    }
}

class Truck implements Vehicle {
    public void rent() {
        System.out.println("Truck rented ");
    }
}


class VehicleFactory {
    public static Vehicle getVehicle(String type) {
        if (type == null) return null;

        switch (type.toLowerCase()) {
            case "car":
                return new Car();
            case "bike":
                return new Bike();
            case "truck":
                return new Truck();
            default:
                throw new IllegalArgumentException("Invalid vehicle type");
        }
    }
}


class RentalService {
    public void processRental(Vehicle vehicle) {
        System.out.println("Processing rental...");
        vehicle.rent();
        System.out.println("Rental completed \n");
    }
}


class RentalThread extends Thread {
    private Vehicle vehicle;
    private RentalService service;

    public RentalThread(Vehicle vehicle, RentalService service) {
        this.vehicle = vehicle;
        this.service = service;
    }

    @Override
    public void run() {
        try {
            System.out.println("Starting rental in thread: " + Thread.currentThread().getName());
            Thread.sleep(2000);

            service.processRental(vehicle);

        } catch (InterruptedException e) {
            System.out.println("Rental interrupted");
        }
    }
}


public class VehicleRentalApp {
    public static void main(String[] args) {

        RentalService service = new RentalService();


        Vehicle v1 = VehicleFactory.getVehicle("car");
        Vehicle v2 = VehicleFactory.getVehicle("bike");
        Vehicle v3 = VehicleFactory.getVehicle("truck");


        new RentalThread(v1, service).start();
        new RentalThread(v2, service).start();
        new RentalThread(v3, service).start();
    }
}