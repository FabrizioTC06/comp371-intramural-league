package comp371.intramural.domain.rules;

import comp371.intramural.domain.Sport;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class SportRulesRegistry {
    private final Map<Sport, SportRules> rulesBySport = new EnumMap<>(Sport.class);

    public SportRulesRegistry(List<SportRules> rules) {
        for (SportRules rule : rules) {
            rulesBySport.put(rule.sport(), rule);
        }
    }

    public static SportRulesRegistry withDefaultRules() {
        return new SportRulesRegistry(List.of(new SoccerRules(), new BasketballRules(), new VolleyballRules()));
    }

    public SportRules rulesFor(Sport sport) {
        SportRules rules = rulesBySport.get(sport);
        if (rules == null) {
            throw new IllegalArgumentException("No rules configured for " + sport + ".");
        }
        return rules;
    }
}
