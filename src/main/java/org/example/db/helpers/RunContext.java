package org.example.db.helpers;

import lombok.Getter;
import org.example.data.ConfigManager;
import org.example.db.dao.AuthorDao;
import org.example.db.dao.ProjectDao;
import org.example.db.entities.Author;
import org.example.db.entities.Project;
import org.example.logger.Log;


@Getter
public final class RunContext {
    private static final String LOG_NAME = "RunContext";
    @Getter(lazy = true)
    private static final RunContext instance = new RunContext();

    private final Project project;
    private final Author author;

    private RunContext() {
        Log.write(LOG_NAME, "Initializing run context");
        var config = ConfigManager
                .getInstance()
                .getCustomConfigSchema()
                .report();

        project = new ProjectDao().getOrCreate(config.projectName());
        author = new AuthorDao().getOrCreate(new Author(
                config.authorName(),
                config.login(),
                config.email()
        ));
    }
}
