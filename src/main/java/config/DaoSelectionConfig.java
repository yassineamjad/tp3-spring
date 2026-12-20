package config;

import dao.DaoApi;
import dao.DaoFile;
import dao.DaoImpl;
import dao.DaoImpl2;
import dao.IDao;
import metier.MetierImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Profile;

public final class DaoSelectionConfig {
    private DaoSelectionConfig() {
    }

    @Configuration
    @Import(MetierImpl.class)
    public static class Primary {
        @Bean
        IDao defaultDao() { return new DaoImpl(); }

        @Bean
        @org.springframework.context.annotation.Primary
        IDao preferredDao() { return new DaoImpl2(); }
    }

    @Configuration
    @Import(MetierImpl.class)
    public static class Alias {
        @Bean(name = {"dao", "daoFile"})
        IDao selectedDao() { return new DaoFile(); }
    }

    @Configuration
    @Import(MetierImpl.class)
    public static class Profiles {
        @Bean
        @Profile("dev")
        IDao devDao() { return new DaoImpl2(); }

        @Bean
        @Profile("prod")
        IDao prodDao() { return new DaoImpl(); }

        @Bean
        @Profile("file")
        IDao fileDao() { return new DaoFile(); }

        @Bean
        @Profile("api")
        IDao apiDao() { return new DaoApi(); }
    }
}
