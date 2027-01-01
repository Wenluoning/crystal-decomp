package com.jackgarden.crystalcage;

import com.jackgarden.crystalcage.modules.CrystalCage;
import com.mojang.logging.LogUtils;
import meteordevelopment.meteorclient.addons.GithubRepo;
import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Modules;
import org.slf4j.Logger;

public class CrystalCageAddon extends MeteorAddon {
   public static final Logger LOG = LogUtils.getLogger();
   public static final Category CATEGORY = new Category("Crystal Cage");

   public void onInitialize() {
      LOG.info("Initializing Crystal Cage addon for Meteor Client 1.21.11");
      Modules.get().add(new CrystalCage());
   }

   public void onRegisterCategories() {
      Modules.registerCategory(CATEGORY);
   }

   public String getPackage() {
      return "com.jackgarden.crystalcage";
   }

   public GithubRepo getRepo() {
      return new GithubRepo("MeteorDevelopment", "meteor-addon-template");
   }
}
