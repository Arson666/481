import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Arrays;
import java.util.PriorityQueue;

class SensorNode {
    long startTime;
    long runTime;
    double xPosition;
    double yPosition;
    double energy;
    int idS;
    int state;
    int timeWake;
    int receive;
    int nextHop;
    double activeTime;
    double sensingRange;
    boolean wokeUp;
    List<Integer> buffer;

    SensorNode() {
        buffer = new ArrayList<>();
        nextHop = -1; // Initialize nextHop to an invalid value
    }
}

class GatewayNode {
    double xPosition;
    double yPosition;
    int numTar;
}

class Target {
	long startTimeT;
    double xPosition;
    double yPosition;
    double speed;
    double direction;
    double totTime;
    int targetGot;
}

public class simulator {
    // Define Constants
    static final int SENSOR_IDLE = 0;
    static final int SENSOR_ACTIVE = 1;
    static final double ACTIVE_DURATION = 0.05;  // 50 msec
    static final double IDLE_THRESHOLD = 2.0;   // 2 seconds
    static final double ALPHA_T = 25e-9;  // Energy dissipated in transmitter electronics per bit (25 nJ/bit)
    static final double ALPHA_A = 50e-12; // Energy dissipated in transmitter amplifier (50 pJ/bit/m^2)
    static final double ALPHA_R = 25e-9;  // Energy dissipated in receiver electronics per bit (25 nJ/bit)

    public static void main(String[] args) {
    	long startTimeSim = System.currentTimeMillis();
  
        // Number of sensors and targets 
    	// uncomment the desired configuration and make sure the undesired ones are commented out
    	int numSensors = 100;
    	//int numSensors = 150;
    	//int numSensors = 200;
    	//int numSensors = 250;
    	
    	double arrival = 0.1;
        //double arrival = 0.2;
        //double arrival = 0.3;
        //double arrival = 0.4;
        //double arrival = 0.5;
    	
        int numTargets = 0;
        int totTargets = 0;
        int targsNotDetec = 0;
        int hold = 1;  
        int y = 0;
        double x = 0;
        double arrived = 0;
        double simDur = 0;
        double throughput = 0;
        double aveTargDet = 0;

        // Initialize sensor nodes, gateway node, and targets
        List<SensorNode> sensors = new ArrayList<>();
        GatewayNode gateway = new GatewayNode();
        List<Target> targets = new ArrayList<>();

        initializeSensorNodes(sensors, numSensors);
        initializeGatewayNode(gateway);
        numTargets++;
        totTargets++;
        initializeTargets(targets); //initialize one targ to make sure things stay in bounds

        System.out.println("Sensor Nodes:");
        for (SensorNode sensor : sensors) {
            System.out.println("Sensor at (" + sensor.xPosition + ", " + sensor.yPosition + ")");
        }

        System.out.println("Gateway Node:");
        System.out.println("Gateway at (" + gateway.xPosition + ", " + gateway.yPosition + ")");

        final int tickDurationMilliseconds = 1;
        double deadTime = 0;

        do {
        	arrived += arrival;
    		
    		if (arrived >= 1.0) {
    			numTargets++;
    			totTargets++;
    			initializeTargets(targets);
    		}
    		
            for (int i = 0; i < sensors.size(); i++) {
                sensorSim(sensors.get(i), gateway, sensors, targets);
                if (sensors.get(i).energy <= 0) {
                	long endTime = System.currentTimeMillis();
                	deadTime = (double) (endTime - sensors.get(i).startTime) / 1000;
                	simDur = (double) (endTime - startTimeSim) / 1000;
                    System.out.println("Sensor " + sensors.get(i).idS + " is dead.");
                    hold = i;
                    i = sensors.size();
                }
            }

            for (int j = 0; j < numTargets; j++) {
                targets.get(j).xPosition += targets.get(j).speed * Math.cos(targets.get(j).direction);
                targets.get(j).yPosition += targets.get(j).speed * Math.sin(targets.get(j).direction);

                if (targets.get(j).xPosition > 1000 || targets.get(j).xPosition < 0 ||
                        targets.get(j).yPosition > 1000 || targets.get(j).yPosition < 0) {
                    targets.remove(j);
                    numTargets--;  // Decrement the number of targets after erasing
                    j--;  // Adjust the loop counter to revisit the current index
                    targsNotDetec++;
                }
            }
            try {
                Thread.sleep(tickDurationMilliseconds);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        } while (sensors.get(hold).energy > 0);
        
        //need to account for the fact that time is moving 1000x faster
        deadTime = deadTime * 1000;
        
        throughput = totTargets / (simDur * 1000);
        
        y = totTargets - targsNotDetec;
        for (int i = 0; i < targets.size(); i++) {
        	x += targets.get(i).totTime * 1000;
        	aveTargDet = x / y;
        }
        
        System.out.println("----------------------SIMULATION HAS ENDED----------------------");
        System.out.println("Number of sensors is " + numSensors);
        System.out.println("Wake-up interval is every " + sensors.get(1).timeWake + " seconds");
        System.out.println("Target arrival rate is " + arrival + " targets per second");
        System.out.println(" ");
        System.out.println("1st sensor died in " + deadTime + " seconds");
        System.out.println("Network throughput is " + throughput);
        System.out.println("The average target detection time is " + aveTargDet + " seconds");
        
        
    }

    // Function to initialize sensor nodes
    static void initializeSensorNodes(List<SensorNode> sensors, int numSensors) {
        Random rand = new Random();
        for (int i = 0; i < numSensors; ++i) {
            SensorNode sensor = new SensorNode();
            sensor.startTime = System.currentTimeMillis();
            sensor.runTime = System.currentTimeMillis();
            sensor.xPosition = rand.nextDouble() * 1000; // Random x-coordinate within a 1000x1000 area
            sensor.yPosition = rand.nextDouble() * 1000; // Random y-coordinate within a 1000x1000 area
            sensor.energy = 1.0; // Initial energy set to 1 Joule
            sensor.idS = i;
            sensor.state = SENSOR_ACTIVE;
            sensor.receive = 0;
            sensor.activeTime = rand.nextInt(10) + 1;
            sensor.sensingRange = 140.0; // Assuming a sensing range of 100 meters
            sensor.wokeUp = false;
            
            // uncomment the desired configuration and make sure the undesired ones are commented out
            sensor.timeWake = 5;
            //sensor.timeWake = 6;
            //sensor.timeWake = 7;
            //sensor.timeWake = 8;
            //sensor.timeWake = 9;
            //sensor.timeWake = 10;

            sensors.add(sensor);
        }
    }

    // Function to initialize the gateway node
    static void initializeGatewayNode(GatewayNode gateway) {
        Random rand = new Random();
        gateway.xPosition = rand.nextDouble() * 1000; // Random x-coordinate within a 1000x1000 area
        gateway.yPosition = rand.nextDouble() * 1000; // Random y-coordinate within a 1000x1000 area
        gateway.numTar = 0;
    }

    // Function to initialize targets
    static void initializeTargets(List<Target> targets) {
        Random rand = new Random();

        Target target = new Target();
        target.startTimeT = System.currentTimeMillis();
        target.xPosition = rand.nextDouble() * 1000; // Random x-coordinate within a 1000x1000 area
        target.yPosition = rand.nextDouble() * 1000; // Random y-coordinate within a 1000x1000 area
        target.speed = rand.nextDouble() * 2 + 4; // Speed between 4 and 6 m/sec
        target.direction = rand.nextDouble() * 360; // Random initial direction
        target.totTime = 0.0;
        target.targetGot = 0;
        targets.add(target);        
    }

    static void sensorSim(SensorNode sensor, GatewayNode gateway,  List<SensorNode> sensors, List<Target> targets) {
        long endTime = System.currentTimeMillis();
        double total = (double) (endTime - sensor.startTime) / 1000;
        double duration = (double) (endTime - sensor.runTime) / 1000;

        if (total >= sensor.activeTime && !sensor.wokeUp) {
            sensor.state = SENSOR_IDLE;
            sensor.wokeUp = true;
            sensor.runTime = System.currentTimeMillis();
            System.out.println(sensor.idS + " is active");
        }

        // Calculate energy consumption based on the sensor state
        if (sensor.state == SENSOR_ACTIVE && sensor.wokeUp) {
            // Check for low energy and transition to sleep state if needed
            if (detectTarget(sensor, targets)) {
                sensor.state = SENSOR_ACTIVE;
                //runDijkstra(sensors, gateway);
                calculateTransmissionEnergy(0, 1000);
                sensor.runTime = System.currentTimeMillis();
            }
            if (sensor.receive == 1) {
                sensor.state = SENSOR_ACTIVE;
                sensor.energy -= calculateReceptionEnergy(1000);
                sensor.receive = 0;
                sensor.runTime = System.currentTimeMillis();
            }
            if (duration <= ACTIVE_DURATION) {
                sensor.energy -= 100000 * 2.5e-8;
                sensor.state = SENSOR_ACTIVE;
            } else {
                sensor.state = SENSOR_IDLE;
                sensor.runTime = System.currentTimeMillis();
            }

        } else if (sensor.state == SENSOR_IDLE) {
            // Check for low energy and transition to sleep state if needed
            if (duration >= sensor.timeWake) {
                sensor.energy -= 1000 * 2.5e-8;
                sensor.state = SENSOR_ACTIVE;
                sensor.runTime = System.currentTimeMillis();
            }
        }
    }
    
    static boolean detectTarget(SensorNode sensor, List<Target> targets) {
        // Calculate the distance between the sensor and the target
        for (int i = 0; i < targets.size(); i++) {
            double distance = calculateDistance(sensor.xPosition, sensor.yPosition, targets.get(i).xPosition, targets.get(i).yPosition);
            if (distance <= 50) {
            	long endTime = System.currentTimeMillis();
                double total = (double) (endTime - targets.get(i).startTimeT) / 1000;
                targets.get(i).totTime = total;
                targets.get(i).targetGot = 1;
                return true; // Target is within sensing range
            }
        }
        return false; // Target is outside the sensing range
    }

    static double calculateDistance(double x1, double y1, double x2, double y2) {
        return Math.sqrt(Math.pow(x2 - x1, 2) + Math.pow(y2 - y1, 2));
    }

    static double calculateTransmissionEnergy(double distance, int bits) {
        double Etx = (ALPHA_T + ALPHA_A * Math.pow(distance, 2)) * bits;
        return Etx;
    }

    // Function to calculate energy for reception
    static double calculateReceptionEnergy(int bits) {
        return ALPHA_R * bits;
    }
    
    static void runDijkstra(List<SensorNode> sensors, GatewayNode gateway) {
        int numNodes = sensors.size() + 1; // Including gateway as a node
        double[] distance = new double[numNodes];
        boolean[] visited = new boolean[numNodes];
        int[] parent = new int[numNodes];

        Arrays.fill(distance, Double.MAX_VALUE);
        Arrays.fill(visited, false);
        Arrays.fill(parent, -1);

        // Distance to the gateway is 0
        distance[sensors.size()] = 0;

        // Priority queue for the minimum distance
        PriorityQueue<Integer> pq = new PriorityQueue<>((node1, node2) -> Double.compare(distance[node1], distance[node2]));

        pq.add(sensors.size());

        while (!pq.isEmpty()) {
            int u = pq.poll();
            visited[u] = true;

            // Update distances
            for (int v = 0; v < numNodes - 1; ++v) {
                if (!visited[v] && sensors.get(v).state != SENSOR_IDLE) {
                    double weight = calculateTransmissionEnergy(calculateDistance(
                            sensors.get(u).xPosition, sensors.get(u).yPosition,
                            (v == sensors.size()) ? gateway.xPosition : sensors.get(v).xPosition,
                            (v == sensors.size()) ? gateway.yPosition : sensors.get(v).yPosition), 1);

                    if (distance[u] + weight < distance[v]) {
                        distance[v] = distance[u] + weight;
                        parent[v] = u;
                        pq.add(v);
                    }
                }
            }
        }

        // Assign nextHop information to each sensor
        for (int i = 0; i < sensors.size(); ++i) {
            int currentNode = i;
            while (parent[currentNode] != -1) {
                currentNode = parent[currentNode];
            }
            sensors.get(i).nextHop = currentNode;
        }
    }
}