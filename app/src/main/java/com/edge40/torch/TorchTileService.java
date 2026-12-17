package com.edge40.torch;

import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

public class TorchTileService extends TileService {

    @Override
    public void onStartListening() {
        super.onStartListening();
        syncTileState();
    }

    @Override
    public void onClick() {
        super.onClick();

        Tile tile = getQsTile();
        boolean currentlyOn = (tile != null && tile.getState() == Tile.STATE_ACTIVE);
        int savedLevel = TorchPrefs.getLevel(this);
        int target = currentlyOn ? 0 : savedLevel;

        TorchExecutor.setBrightness(target, (success, error) -> {
            Tile t = getQsTile();
            if (t == null) return;

            if (success) {
                t.setState(target > 0 ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
                t.setLabel(target > 0 ? "Torch (" + target + ")" : "Edge 40 Torch");
            } else {
                t.setState(Tile.STATE_UNAVAILABLE);
                t.setLabel("Root Error");
            }
            t.updateTile();
        });
    }

    private void syncTileState() {
        int savedLevel = TorchPrefs.getLevel(this);
        TorchExecutor.readBrightness((brightness, error) -> {
            Tile t = getQsTile();
            if (t == null) return;

            if (error != null) {
                t.setState(Tile.STATE_UNAVAILABLE);
                t.setLabel("Root Error");
            } else if (brightness > 0) {
                t.setState(Tile.STATE_ACTIVE);
                t.setLabel("Torch (" + brightness + ")");
            } else {
                t.setState(Tile.STATE_INACTIVE);
                t.setLabel("Torch (" + savedLevel + ")");
            }
            t.updateTile();
        });
    }
}
