import config.AppConfig;
import config.DaoSelectionConfig;
import metier.IMetier;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class Main {
    public static void main(String[] args) {
        String mode = args.length == 0 ? "property" : args[0];
        try (var context = new AnnotationConfigApplicationContext()) {
            switch (mode) {
                case "property" -> context.register(AppConfig.class);
                case "primary" -> context.register(DaoSelectionConfig.Primary.class);
                case "alias" -> context.register(DaoSelectionConfig.Alias.class);
                case "dev", "prod", "file", "api" -> {
                    context.getEnvironment().setActiveProfiles(mode);
                    context.register(DaoSelectionConfig.Profiles.class);
                }
                default -> throw new IllegalArgumentException("Mode inconnu : " + mode);
            }
            context.refresh();
            System.out.println("Résultat = " + context.getBean(IMetier.class).calcul());
        }
    }
}
