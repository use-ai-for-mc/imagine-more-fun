package com.chenweikeng.imf.nra.config;

import com.chenweikeng.imf.nra.config.ui.ImfSettingsScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

public class ModMenuApiImpl implements ModMenuApi {
  @Override
  public ConfigScreenFactory<?> getModConfigScreenFactory() {
    return ImfSettingsScreen::settings;
  }
}
