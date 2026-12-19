import obj.Config;
import obj.Railway;

import java.io.IOException;
import java.net.URISyntaxException;
import java.net.UnknownHostException;

import javax.naming.NameNotFoundException;

public class Main implements Callbacks {
    private RailwayManager railwayManager;
    private Railway railway;
    private boolean muteBell = false;
    private ChartManager chartManager;
    private boolean newChanges = false;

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

    private void run() throws IOException, InterruptedException {
        this.railwayManager.connect();

        do {
            this.chartManager.setContacts(this.railwayManager.requestContacts());
            this.chartManager.setContacts(null);

            long sleepT = this.chartManager.tick();

            if (newChanges) {
                this.railwayManager.setRailway(false); // TODO: investigate wether non-blocking send can cause problems.
                this.newChanges = false;
            }

            Thread.sleep(Math.min(Config.getConfig().sleepMs, sleepT));
        } while (!this.chartManager.isTerminated());

        this.railwayManager.disconnect(true, true);
    }

    static void main(String[] args) throws Exception {
        boolean useSim = true;
        boolean useRailway = true;
        if (args.length > 1) {
            useSim = args[1] == "simulation";
        }

        if (args.length > 2) {
            useRailway = args[2] == "railway";
        }

        try {
            Main program = new Main(useSim, useRailway);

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
                program.run();
            } catch (Exception e) {
                program.railwayManager.stopAllTrains();
                program.railwayManager.setRailway(true);
                System.err.println("FATAL ERROR: STOPPING RAILWAY");
                System.err.println(e);
            }

        } catch (Exception e) {
            System.err.println("FATAL ERROR: WHEN TRYING TO CONNECT TO RAILWAY");
            System.err.println(e);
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
