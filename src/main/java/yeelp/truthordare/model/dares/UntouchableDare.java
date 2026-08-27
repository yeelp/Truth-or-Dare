package yeelp.truthordare.model.dares;

public final class UntouchableDare extends AbstractFailableDamageDare {
    @Override
    public String getName() {
        return "untouchable";
    }

    @Override
    protected boolean checksAttacker() {
        return false;
    }

    @Override
    protected String getDescriptionSnippet() {
        return "take any damage";
    }
}
