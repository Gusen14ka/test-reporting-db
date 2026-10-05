package org.example.db.helpers;

import lombok.Getter;
import org.example.data.ConfigManager;
import org.example.db.dao.AuthorDao;
import org.example.db.dao.ProjectDao;
import org.example.db.dao.SessionDao;
import org.example.db.dao.TestDao;
import org.example.db.dto.TestReport;
import org.example.db.entities.Author;
import org.example.db.entities.Project;
import org.example.db.entities.Session;
import org.example.db.entities.TestModel;
import org.example.utils.EnvUtils;


public final class DbTestReporter {
    private final static String LOG_NAME = "DbTestReporter";
    @Getter(lazy = true)
    private final static DbTestReporter instance = new DbTestReporter();

    private final Project project;
    private final Author author;
    private final long sessionId;
    private final String env;
    private final String browser;

    private final TestDao testDao = new TestDao();

    private DbTestReporter() {
        var config = ConfigManager
                .getInstance()
                .getCustomConfigSchema()
                .report();

        ProjectDao projectDao = new ProjectDao();
        project = projectDao.getOrCreate(
                config.projectName()
        );

        AuthorDao authorDao = new AuthorDao();
        author = authorDao.getOrCreate(new Author(
                config.authorName(),
                config.login(),
                config.email()
        ));

        if (config.env() == null || config.env().isBlank()) {
            env = EnvUtils.getHostName();
        } else {
            env = config.env();
        }

        SessionDao sessionDao = new SessionDao();
        sessionId = sessionDao.insert(Session.newRunSession());

        browser = ConfigManager.getInstance().getCustomConfigSchema().browser();
    }

    public void report(TestReport report) {
        var testModel = new TestModel(
                report.name(),
                report.status().getId(),
                report.methodName(),
                project.getId(),
                sessionId,
                report.startTime(),
                report.endTime(),
                env,
                browser,
                author.getId()
        );

        testDao.insert(testModel);
    }
}
