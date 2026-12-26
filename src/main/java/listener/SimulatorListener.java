
package listener;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

import simulator.BallSimulatorTask;

@WebListener
public class SimulatorListener implements ServletContextListener {

    private ScheduledExecutorService scheduler;

    @Override
    public void contextInitialized(ServletContextEvent event) {

        System.out.println("Krikbuzz Simulator Started!");

        scheduler = Executors.newSingleThreadScheduledExecutor();

        BallSimulatorTask task = new BallSimulatorTask();

        scheduler.scheduleAtFixedRate(() -> {

            try {
                task.run();

            } catch (Exception e) {

                System.out.println("Simulator Error:");
                e.printStackTrace();
            }

        }, 0, 3, TimeUnit.SECONDS);
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {

        System.out.println("Krikbuzz Simulator Stopped!");

        if (scheduler != null) {
            scheduler.shutdownNow();
        }
    }
}
