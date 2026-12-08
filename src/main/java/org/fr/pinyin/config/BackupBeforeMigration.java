package org.fr.pinyin.config;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.flywaydb.core.api.MigrationInfoService;
import org.springframework.boot.flyway.autoconfigure.FlywayMigrationStrategy;
import org.springframework.stereotype.Component;

/** An existing database is only migrated after being copied. */
@Component
class BackupBeforeMigration implements FlywayMigrationStrategy {

    private final DatabaseBackup backup;

    BackupBeforeMigration(DatabaseBackup backup) {
        this.backup = backup;
    }

    @Override
    public void migrate(Flyway flyway) {
        MigrationInfoService migrations = flyway.info();
        MigrationInfo current = migrations.current();
        boolean isUpgrade = current != null && migrations.pending().length > 0;
        if (isUpgrade) {
            backup.create(flyway.getConfiguration().getDataSource(), current.getVersion().getVersion());
        }
        flyway.migrate();
    }
}
