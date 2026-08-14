package net.bibirclient.module.impl.misc;

import me.zero.alpine.listener.Subscribe;
import net.bibirclient.event.impl.EventPacket;
import net.bibirclient.module.Category;
import net.bibirclient.module.Module;
import net.bibirclient.module.ModuleInfo;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C01PacketChatMessage;

import java.util.List;

@ModuleInfo(
        name="AntiMute",
        description = "",
        category = Category.Misc
)
public class AntiMute extends Module {
    private String getFixedMessage(String message) {
        return message
                .replace('а', 'ɑ').replace('А', 'Α')
                .replace('б', 'ƃ').replace('Б', 'Ƃ')
                .replace('в', 'ʙ').replace('В', 'Β')
                .replace('г', 'ґ').replace('Г', 'Γ')
                .replace('д', 'ɡ').replace('Д', 'Ԭ')
                .replace('е', 'ę').replace('Е', 'E')
                .replace('ё', 'ĕ').replace('Ё', 'Ė')
                .replace('ж', 'ӝ').replace('Ж', 'Ӝ')
                .replace('з', 'ӟ').replace('З', 'Ӟ')
                .replace('и', 'ͷ').replace('И', 'Ͷ')
                .replace('й', 'ҋ').replace('Й', 'Ҋ')
                .replace('к', 'қ').replace('К', 'Қ')
                .replace('л', 'ԓ').replace('Л', 'Ԓ')
                .replace('м', 'ӎ').replace('М', 'Ӎ')
                .replace('н', 'ң').replace('Н', 'Ң')
                .replace('о', 'ѻ').replace('О', 'Ѻ')
                .replace('п', 'π').replace('П', 'Π')
                .replace('р', 'թ').replace('Р', 'Ҏ')
                .replace('с', 'ϲ').replace('С', 'Ϲ')
                .replace('т', 'ͳ').replace('Т', 'Τ')
                .replace('у', 'ӯ').replace('У', 'Ӯ')
                .replace('ф', 'φ').replace('Ф', 'Φ')
                .replace('х', 'χ').replace('Х', 'Ӽ')
                .replace('ц', 'ҵ').replace('Ц', 'Ҵ')
                .replace('ч', 'ҷ').replace('Ч', 'Ɥ')
                .replace('ш', 'ա').replace('Ш', 'ᘺ')
                .replace('щ', 'ϣ').replace('Щ', 'Ϣ')
                .replace('ъ', 'Ђ').replace('ь', 'ƅ')
                .replace('ы', 'ӹ').replace('Ы', 'Ӹ')
                .replace('э', 'ӭ').replace('Э', 'Ӭ');
                //.replace('ю', '').replace('Ю', '')
                //.replace('я', '').replace('Я', '')
    }

    @Subscribe
    public void onPacket(EventPacket e) {
        Packet<?> packet = e.getPacket();
        if (packet instanceof C01PacketChatMessage) {
            ((C01PacketChatMessage) packet).setMessage(getFixedMessage(((C01PacketChatMessage) packet).getMessage()));
        }
    }
}
