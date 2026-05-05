package com.cleanator.api.service;

import com.cleanator.controller.rmi.RobotClient;
import com.cleanator.core.model.CleaningTask;
import com.cleanator.core.model.RobotState;
import com.cleanator.core.model.SensorData;
import org.springframework.stereotype.Service;

/**
 * Spring service layer — wraps the RMI RobotClient for REST controller use.
 */
@Service
public class RobotApiService {

    private final RobotClient client;

    public RobotApiService() throws Exception {
        this.client = new RobotClient();
    }

    public RobotState getState()                    { try { return client.getState(); } catch (Exception e) { return RobotState.ERROR; } }
    public String startCleaning(CleaningTask task)  { try { return client.startCleaning(task); } catch (Exception e) { return "ERROR: " + e.getMessage(); } }
    public void stopCleaning()                      { try { client.stopCleaning(); } catch (Exception ignored) {} }
    public void returnToDock()                      { try { client.returnToDock(); } catch (Exception ignored) {} }
    public SensorData getSensorData()               { try { return client.getSensorData(); } catch (Exception e) { return null; } }
    public long ping()                              { try { return client.robotService().ping(); } catch (Exception e) { return -1; } }
}