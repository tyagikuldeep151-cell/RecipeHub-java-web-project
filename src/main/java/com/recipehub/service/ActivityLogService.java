package com.recipehub.service;

import com.recipehub.dao.ActivityDAO;
import java.sql.SQLException;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Queues audit writes so user-facing requests are not blocked by logging. */
public final class ActivityLogService implements AutoCloseable {
  public static final String CONTEXT_ATTRIBUTE = ActivityLogService.class.getName();

  private static final Logger LOGGER = Logger.getLogger(ActivityLogService.class.getName());

  private final ActivityDAO activityDAO = new ActivityDAO();
  private final ExecutorService executor = new ThreadPoolExecutor(
    2,
    2,
    0L,
    TimeUnit.MILLISECONDS,
    new ArrayBlockingQueue<>(256),
    runnable -> {
      Thread worker = new Thread(runnable, "recipehub-activity-log");
      worker.setDaemon(true);
      return worker;
    },
    new ThreadPoolExecutor.CallerRunsPolicy()
  );

  public void record(long actorId, String action) {
    executor.execute(new Runnable() {
      @Override
      public void run() {
        try {
          activityDAO.record(actorId, action);
        } catch (SQLException exception) {
          LOGGER.log(Level.WARNING, "Unable to persist activity log entry", exception);
        }
      }
    });
  }

  @Override
  public void close() {
    executor.shutdown();
    try {
      if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
        executor.shutdownNow();
      }
    } catch (InterruptedException exception) {
      executor.shutdownNow();
      Thread.currentThread().interrupt();
    }
  }
}
