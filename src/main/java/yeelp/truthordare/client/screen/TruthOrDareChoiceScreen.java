package yeelp.truthordare.client.screen;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import yeelp.truthordare.ModConfig;
import yeelp.truthordare.network.TODChoicePayload;
import yeelp.truthordare.network.TruthOrDareNetworkInfo;

import java.util.Arrays;
import java.util.Iterator;
import java.util.PrimitiveIterator.OfInt;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class TruthOrDareChoiceScreen extends Screen {

    private static final int TEXT_SPACING = 10, MAX_WIDTH = 20;
    private final TruthOrDareNetworkInfo left, right;

    public TruthOrDareChoiceScreen(TruthOrDareNetworkInfo left, TruthOrDareNetworkInfo right) {
        super(Text.of(left.isTruth() ^ right.isTruth() ? "Truth or Dare?" : "Pick " + (left.isTruth() ? "Truth!" : "Dare!")));
        this.left = left;
        this.right = right;
    }

    private final class ChoiceButton {
        private final TruthOrDareNetworkInfo info;
        private final Text text;
        private final int xPos;

        ChoiceButton(TruthOrDareNetworkInfo info, int xPos) {
            this.info = info;
            this.text = Text.of(getTextFor(this.info));
            this.xPos = xPos;
        }

        ButtonWidget asButton() {
            return new ButtonWidget.Builder(this.text, (button) -> {
                ClientPlayNetworking.send(new TODChoicePayload(this.info));
                TruthOrDareChoiceScreen.this.close();
            }).width(TruthOrDareChoiceScreen.this.width/3).position(this.xPos, TruthOrDareChoiceScreen.this.height/2 - 2*TEXT_SPACING).build();
        }
    }

    @Override
    protected void init() {
        super.init();
        int xRight = 2 * this.width / 3;
        OfInt xs = IntStream.of(0, xRight).iterator();
        Iterator<TruthOrDareNetworkInfo> entries = Stream.of(this.left, this.right).iterator();
        while(entries.hasNext()) {
            this.addDrawableChild(new ChoiceButton(entries.next(), xs.next()).asButton());
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        super.render(context, mouseX, mouseY, deltaTicks);
        //TODO Client side UI design
    }

    private static String getTextFor(TruthOrDareNetworkInfo info) {
        if(ModConfig.getInstance().game.difficultyMode.option().shouldShowInfo()) {
            Iterator<String> strings = Arrays.stream(info.description().split(" ")).iterator();
            StringBuilder sb = new StringBuilder();
            while(strings.hasNext()) {
                do {
                    sb.append(strings.next()).append(" ");
                } while(sb.length() < MAX_WIDTH && strings.hasNext());
                sb.append(System.lineSeparator());
            }
            return sb.toString();
        }
        return info.isDare() ? "DARE" : "TRUTH";
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
