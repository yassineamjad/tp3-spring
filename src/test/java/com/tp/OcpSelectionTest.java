package test;

import config.AppConfig;
import config.DaoSelectionConfig;
import metier.IMetier;
import org.junit.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.MapPropertySource;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

public class OcpSelectionTest {
    @Test
    public void selectsByProfile() {
        for (var entry : Map.of("dev", 300.0, "prod", 200.0, "file", 360.0, "api", 440.0).entrySet()) {
            try (var context = new AnnotationConfigApplicationContext()) {
                context.getEnvironment().setActiveProfiles(entry.getKey());
                context.register(DaoSelectionConfig.Profiles.class);
                context.refresh();
                assertEquals(entry.getValue(), context.getBean(IMetier.class).calcul(), 0.001);
            }
        }
    }

    @Test
    public void selectsByPrimaryAndAlias() {
        try (var context = new AnnotationConfigApplicationContext(DaoSelectionConfig.Primary.class)) {
            assertEquals(300.0, context.getBean(IMetier.class).calcul(), 0.001);
        }
        try (var context = new AnnotationConfigApplicationContext(DaoSelectionConfig.Alias.class)) {
            assertSame(context.getBean("dao"), context.getBean("daoFile"));
            assertEquals(360.0, context.getBean(IMetier.class).calcul(), 0.001);
        }
    }

    @Test
    public void selectsByExternalProperty() {
        try (var context = new AnnotationConfigApplicationContext()) {
            context.getEnvironment().getPropertySources().addFirst(
                    new MapPropertySource("test", Map.of("dao.target", "daoApi")));
            context.register(AppConfig.class);
            context.refresh();
            assertEquals(440.0, context.getBean(IMetier.class).calcul(), 0.001);
        }
    }
}
