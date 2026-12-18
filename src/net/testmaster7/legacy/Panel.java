package net.testmaster7.legacy;

import java.util.ArrayList;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.text.Text;
import static net.testmaster7.legacy.Engine.*;

final class Panel extends Screen {
    private static final int LILAC=0xffc3a0ff, WHITE=0xfff5f2ff, MUTED=0xffb6b2bf;
    private final Screen parent;
    private ServerInfo candidate;
    private int x,y;
    private final ArrayList<ServerInfo> entries = new ArrayList<>();

    Panel(Screen parent) {
        super(Text.literal("Legacy Network Engine"));
        this.parent = parent;
        if (parent instanceof MultiplayerScreen m) {
            var servers = m.getServerList();
            for (int i=0; i<servers.size(); i++) entries.add(servers.get(i));
        }
        choose();
    }
    private void choose() {
        var routes = new ArrayList<Settings.Route>();
        for (var info: entries) routes.add(new Settings.Route(info.name,
            info.getStatus()==ServerInfo.Status.SUCCESSFUL ? info.ping : -1));
        int index = prefs.best(routes);
        candidate = index < 0 ? null : entries.get(index);
    }
    @Override protected void init() { x=(width-288)/2; y=(height-162)/2; }
    @Override public void close() { client.setScreen(parent); }
    @Override public boolean shouldPause() { return false; }
    private void box(DrawContext d,int a,int b,int w,int h,int color) {
        d.fill(x+a,y+b,x+a+w,y+b+h,color);
    }
    private void label(DrawContext d,String s,int a,int b,int color) {
        d.drawTextWithShadow(textRenderer,s,x+a,y+b,color);
    }
    private boolean hit(double mx,double my,int a,int b,int w,int h) {
        return mx>=x+a && mx<x+a+w && my>=y+b && my<y+b+h;
    }
    @Override public void render(DrawContext d,int mx,int my,float delta) {
        super.render(d,mx,my,delta);
        box(d,0,0,288,162,0xffa989da);
        box(d,1,1,286,160,0xff15141b);
        for (int i=0;i<4;i++) box(d,13+i*4,21-i*3,3,3+i*3,LILAC);
        label(d,"Legacy Network Engine",36,13,0xffffd458);
        label(d,"X",268,13,hit(mx,my,260,5,24,24)?WHITE:MUTED);
        box(d,13,31,262,1,0xff51475f);
        label(d,net.minecraft.client.resource.language.I18n.translate("legacy_network_engine.ui.c843e58d"),13,42,WHITE);
        box(d,247,39,28,14,prefs.enabled?0xff9966de:0xff504c58);
        box(d,prefs.enabled?263:249,41,10,10,WHITE);
        label(d,net.minecraft.client.resource.language.I18n.translate("legacy_network_engine.ui.3da6e393"),13,63,MUTED);
        for(int i=0;i<4;i++) {
            int left=13+67*i;
            String region=Settings.REGIONS.get(i);
            boolean selected=prefs.region.equals(region);
            box(d,left,78,61,22,selected?LILAC:hit(mx,my,left,78,61,22)?0xff514760:0xff33323a);
            if(selected) {
                String s="+ "+region;
                d.drawText(textRenderer,s,x+left+(61-textRenderer.getWidth(s))/2,y+85,0xff20172b,false);
            } else d.drawCenteredTextWithShadow(textRenderer,region,x+left+30,y+85,WHITE);
        }
        String status=net.minecraft.client.resource.language.I18n.translate("legacy_network_engine.ui.aeda61b7").replace("{}",prefs.region);
        if(client.player!=null && client.getNetworkHandler()!=null) {
            var entry=client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
            status=entry==null?net.minecraft.client.resource.language.I18n.translate("legacy_network_engine.ui.4f60b72b"):net.minecraft.client.resource.language.I18n.translate("legacy_network_engine.ui.d3780adc").replace("{}",String.valueOf(entry.getLatency()));
        }
        if(parent instanceof MultiplayerScreen) status=net.minecraft.client.resource.language.I18n.translate("legacy_network_engine.ui.eba84e36").replace("{}",prefs.region);
        if(!prefs.enabled) status=net.minecraft.client.resource.language.I18n.translate("legacy_network_engine.ui.484f54c8");
        if(candidate!=null) {
            box(d,13,106,262,22,hit(mx,my,13,106,262,22)?0xff514760:0xff30293e);
            status="Join "+textRenderer.trimToWidth(candidate.name,156)+"  "+candidate.ping+" ms";
        }
        label(d,prefs.warning.isEmpty()?status:prefs.warning,16,113,candidate==null?MUTED:LILAC);
        box(d,13,133,262,1,0xff51475f);
        label(d,net.minecraft.client.resource.language.I18n.translate("legacy_network_engine.ui.a1377494").replace("{}",key.getBoundKeyLocalizedText().getString()),13,143,WHITE);
        label(d,net.minecraft.client.resource.language.I18n.translate("legacy_network_engine.ui.fe0ac7fb"),211,143,WHITE);
    }
    @Override public boolean mouseClicked(Click c,boolean twice) {
        if(c.button()!=0) return false;
        double a=c.x(),b=c.y();
        if(hit(a,b,260,5,24,24)) close();
        else if(hit(a,b,242,35,38,22)) { prefs.toggle(); choose(); }
        else if(candidate!=null && parent instanceof MultiplayerScreen m && hit(a,b,13,106,262,22)) {
            m.connect(candidate);
        } else for(int i=0;i<4;i++) if(hit(a,b,13+67*i,78,61,22)) {
            prefs.select(Settings.REGIONS.get(i)); choose();
        }
        return true;
    }
    @Override public boolean keyPressed(KeyInput input) {
        if(key.matchesKey(input)) {
            if(input.hasShift()) close();
            else { prefs.toggle(); choose(); }
            return true;
        }
        return super.keyPressed(input);
    }
}
