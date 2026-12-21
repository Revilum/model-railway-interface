import obj.Config;
import obj.Railway;

import java.io.IOException;
import java.net.URISyntaxException;
import java.net.UnknownHostException;
import java.util.Timer;
import java.util.TimerTask;

import javax.naming.NameNotFoundException;

public class Main extends TimerTask implements Callbacks {
    private RailwayManager railwayManager;
    private Railway railway;
    private boolean muteBell = false;
    private ChartManager chartManager;
    private boolean newChanges = false;
    private Timer sleepTimer= new Timer();

    Main(boolean useSimulation, boolean useTestTrack) throws UnknownHostException, IOException, URISyntaxException {
        Config conf = Config.getConfig();
        if (useTestTrack) {
            this.railway = conf.testTrack;
        } else {
            this.railway = conf.railway;
        }
        if (useSimulation) {
            this.railwayManager = new RailwayManager(railway.simulationAddresses);
        } else {
            this.railwayManager = new RailwayManager(railway.railwayAddresses);
        }

        this.chartManager = new ChartManager(this, this.railway);
    }

    private synchronized void tick() throws IOException {
        long sleepT = this.chartManager.tick();

        if (newChanges) {
            this.railwayManager.setRailway(false); // TODO: investigate wether non-blocking send can cause problems.
            this.newChanges = false;
        }

        this.sleepTimer.cancel();
        this.sleepTimer.schedule(this, sleepT);
    }

    //method is only called by the timer.
    @Override
    public void run() {
        try {
            this.tick();
        } catch (IOException e) {
            try {
                this.railwayManager.disconnect(true, true);
            } catch (IOException e1) {
                System.err.println("ERROR WHILE DISCONNECTING FROM THE RAILWAY");
                System.err.println(e);
            }
            System.err.println("An error occured while sending a railway status.");
            System.err.println(e);
        }
    }

    private void execute() throws IOException, InterruptedException {
        this.railwayManager.connect();

        do {
            this.chartManager.setContacts(this.railwayManager.requestContacts());

            this.tick();

            Thread.sleep(Config.getConfig().sleepMs);
        } while (!this.chartManager.isTerminated());

        this.railwayManager.disconnect(true, true);
    }

    static void main(String[] args) throws Exception {
        boolean useSim = true;
        boolean useTestTrack = false;
        if (args.length > 1) {
            useSim = args[1] == "simulation";
        }

        if (args.length > 2) {
            useTestTrack = args[2] == "testTrack";
        }

        try {
            Main program = new Main(useSim, useTestTrack);

            Runtime.getRuntime().addShutdownHook(new Thread() {
                @Override
                public void run() {
                    try {
                        program.railwayManager.disconnect(true, true);
                    } catch (IOException e) {

                    }
                }
            });

            try {
                program.execute();
            } catch (Exception e) {
                program.railwayManager.stopAllTrains();
                program.railwayManager.setRailway(true);
                System.err.println("FATAL ERROR: STOPPING RAILWAY");
                e.printStackTrace(System.err);
            }

        } catch (Exception e) {
            System.err.println("FATAL ERROR: WHEN TRYING TO CONNECT TO RAILWAY");
            e.printStackTrace(System.err);
        }
    }

    @Override
    public void setPoint(int i, boolean branch) {
        try {
            this.railwayManager.setPoint("PNT_" + i, branch);
            newChanges = true;
        } catch (NameNotFoundException e) {
            System.err.println(e);
        }

    }

    @Override
    public void setLight(int i, boolean on) {
        try {
            this.railwayManager.setLight("L_" + i, on);
            newChanges = true;
        } catch (NameNotFoundException e) {
            System.err.println(e);
        }
    }

    @Override
    public void setSpeed(int trackId, int speed) {
        try {
            railwayManager.setTrack(this.railway.tracks[trackId], speed == 0 ? 0 : speed > 0 ? 1 : 2, Math.abs(speed));
            newChanges = true;
        } catch (NameNotFoundException e) {
            System.err.println(e);
        }
    }

    @Override
    public void setSignal(int trackId, int signalI, boolean[] color) {
        try {
            railwayManager.setSignal(this.railway.tracks[trackId], signalI, color);
            newChanges = true;
        } catch (NameNotFoundException e) {
            System.err.println(e);
        }
    }

    @Override
    public void setGate(int i, boolean close) {
        try {
            this.railwayManager.setGate("Gate_" + i, close);
            newChanges = true;
        } catch (NameNotFoundException e) {
            System.err.println(e);
        }
    }

    @Override
    public void ringBell(boolean on) {
        if (!muteBell) {
            try {
                this.railwayManager.setBell("Bell_0", on);
                newChanges = true;
            } catch (NameNotFoundException e) {
                System.err.println(e);
            }
        }
    }

    @Override
    public void muteBell(boolean mute) {
        this.muteBell = mute;
    }
}
