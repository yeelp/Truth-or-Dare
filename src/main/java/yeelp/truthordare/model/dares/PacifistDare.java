package yeelp.truthordare.model.dares;

public final class PacifistDare extends AbstractFailableDamageDare {
    @Override
    public String getName() {
        return "pacifist";
    }

    @Override
    protected boolean checksAttacker() {
        return true;
    }

    @Override
    protected String getDescriptionSnippet() {
        return "damage any mob";
    }
}
