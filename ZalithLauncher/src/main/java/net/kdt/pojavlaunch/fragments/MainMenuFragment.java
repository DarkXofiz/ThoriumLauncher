package net.kdt.pojavlaunch.fragments;

import static com.movtery.zalithlauncher.event.single.RefreshVersionsEvent.MODE.END;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.movtery.anim.AnimPlayer;
import com.movtery.anim.animations.Animations;
import com.movtery.zalithlauncher.InfoCenter;
import com.movtery.zalithlauncher.R;
import com.movtery.zalithlauncher.databinding.FragmentLauncherBinding;
import com.movtery.zalithlauncher.event.single.AccountUpdateEvent;
import com.movtery.zalithlauncher.event.single.LaunchGameEvent;
import com.movtery.zalithlauncher.event.single.RefreshVersionsEvent;
import com.movtery.zalithlauncher.feature.mod.ModUtils;
import com.movtery.zalithlauncher.feature.version.Version;
import com.movtery.zalithlauncher.feature.version.utils.VersionIconUtils;
import com.movtery.zalithlauncher.feature.version.VersionInfo;
import com.movtery.zalithlauncher.feature.version.VersionsManager;
import com.movtery.zalithlauncher.renderer.Renderers;
import com.movtery.zalithlauncher.renderer.RendererInterface;
import com.movtery.zalithlauncher.setting.AllSettings;
import com.movtery.zalithlauncher.task.TaskExecutors;
import com.movtery.zalithlauncher.ui.fragment.AboutFragment;
import com.movtery.zalithlauncher.ui.fragment.AccountFragment;
import com.movtery.zalithlauncher.ui.fragment.ControlButtonFragment;
import com.movtery.zalithlauncher.ui.fragment.DownloadFragment;
import com.movtery.zalithlauncher.ui.fragment.FilesFragment;
import com.movtery.zalithlauncher.ui.fragment.FragmentWithAnim;
import com.movtery.zalithlauncher.ui.fragment.ModsFragment;
import com.movtery.zalithlauncher.ui.fragment.SettingsFragment;
import com.movtery.zalithlauncher.ui.fragment.VersionManagerFragment;
import com.movtery.zalithlauncher.ui.fragment.VersionSelectorFragment;
import com.movtery.zalithlauncher.ui.fragment.VersionsListFragment;
import com.movtery.zalithlauncher.ui.subassembly.account.AccountViewWrapper;
import com.movtery.zalithlauncher.utils.path.PathManager;
import com.movtery.zalithlauncher.utils.ZHTools;
import com.movtery.zalithlauncher.utils.anim.ViewAnimUtils;

import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.progresskeeper.ProgressKeeper;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.io.File;
import java.util.List;

public class MainMenuFragment extends FragmentWithAnim {
    public static final String TAG = "MainMenuFragment";
    private static final int[] FPS_STEPS = {60, 120, 260};
    private static final int FPS_UNLIMITED = 260;
    private FragmentLauncherBinding binding;
    private AccountViewWrapper accountViewWrapper;

    public MainMenuFragment() {
        super(R.layout.fragment_launcher);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentLauncherBinding.inflate(getLayoutInflater());
        accountViewWrapper = new AccountViewWrapper(this, binding.viewAccount);
        accountViewWrapper.refreshAccountInfo();
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding.aboutText.setText(InfoCenter.replaceName(requireActivity(), R.string.about_tab));
        binding.aboutButton.setOnClickListener(v -> ZHTools.swapFragmentWithAnim(this, AboutFragment.class, AboutFragment.TAG, null));
        binding.customControlButton.setOnClickListener(v -> ZHTools.swapFragmentWithAnim(this, ControlButtonFragment.class, ControlButtonFragment.TAG, null));
        binding.openMainDirButton.setOnClickListener(v -> {
            Bundle bundle = new Bundle();
            bundle.putString(FilesFragment.BUNDLE_LIST_PATH, PathManager.DIR_GAME_HOME);
            ZHTools.swapFragmentWithAnim(this, FilesFragment.class, FilesFragment.TAG, bundle);
        });
        binding.installJarButton.setOnClickListener(v -> runInstallerWithConfirmation(false));
        binding.installJarButton.setOnLongClickListener(v -> {
            runInstallerWithConfirmation(true);
            return true;
        });
        binding.shareLogsButton.setOnClickListener(v -> ZHTools.shareLogs(requireActivity()));

        binding.version.setOnClickListener(v -> {
            if (!isTaskRunning()) {
                ZHTools.swapFragmentWithAnim(this, VersionsListFragment.class, VersionsListFragment.TAG, null);
            } else {
                ViewAnimUtils.setViewAnim(binding.version, Animations.Shake);
                TaskExecutors.runInUIThread(() -> Toast.makeText(requireContext(), R.string.version_manager_task_in_progress, Toast.LENGTH_SHORT).show());
            }
        });
        binding.managerProfileButton.setOnClickListener(v -> {
            if (!isTaskRunning()) {
                ViewAnimUtils.setViewAnim(binding.managerProfileButton, Animations.Pulse);
                ZHTools.swapFragmentWithAnim(this, VersionManagerFragment.class, VersionManagerFragment.TAG, null);
            } else {
                ViewAnimUtils.setViewAnim(binding.managerProfileButton, Animations.Shake);
                TaskExecutors.runInUIThread(() -> Toast.makeText(requireContext(), R.string.version_manager_task_in_progress, Toast.LENGTH_SHORT).show());
            }
        });

        binding.playButton.setOnClickListener(v -> EventBus.getDefault().post(new LaunchGameEvent()));
        binding.navPlay.setOnClickListener(v -> EventBus.getDefault().post(new LaunchGameEvent()));

        binding.navMods.setOnClickListener(v -> openDownloadTab(DownloadFragment.TAB_MODS));
        binding.navResourcePack.setOnClickListener(v -> openDownloadTab(DownloadFragment.TAB_RESOURCE_PACKS));
        binding.navShaders.setOnClickListener(v -> openDownloadTab(DownloadFragment.TAB_SHADERS));
        binding.navInstalled.setOnClickListener(v -> openGuarded(VersionManagerFragment.class, VersionManagerFragment.TAG, true));
        binding.navSettings.setOnClickListener(v -> ZHTools.swapFragmentWithAnim(this, SettingsFragment.class, SettingsFragment.TAG, null));
        binding.navSkins.setOnClickListener(v -> ZHTools.swapFragmentWithAnim(this, AccountFragment.class, AccountFragment.TAG, null));

        binding.chipRenderer.setOnClickListener(v -> ZHTools.swapFragmentWithAnim(this, SettingsFragment.class, SettingsFragment.TAG, null));
        binding.chipControls.setOnClickListener(v -> ZHTools.swapFragmentWithAnim(this, ControlButtonFragment.class, ControlButtonFragment.TAG, null));
        binding.chipFps.setOnClickListener(v -> {
            AllSettings.getGameMaxFps().put(nextFpsStep(AllSettings.getGameMaxFps().getValue())).save();
            refreshChips();
        });

        binding.installedModsButton.setOnClickListener(v -> openInstalledMods());
        binding.browseModsButton.setOnClickListener(v -> openDownloadTab(DownloadFragment.TAB_MODS));
        binding.installLoaderButton.setOnClickListener(v -> openGuarded(VersionSelectorFragment.class, VersionSelectorFragment.TAG, false));

        binding.changelogTitle.setText(getString(R.string.main_changelog_title, ZHTools.getVersionName()));
        binding.discordButton.setOnClickListener(v -> ZHTools.openLink(requireActivity(), "https://discord.gg/yDDkTHp4cJ"));
        binding.githubButton.setOnClickListener(v -> ZHTools.openLink(requireActivity(), "https://github.com/ZalithLauncher/ZalithLauncher"));

        binding.versionName.setSelected(true);
        binding.versionInfo.setSelected(true);

        refreshCurrentVersion();
    }

    private void refreshCurrentVersion() {
        Version version = VersionsManager.INSTANCE.getCurrentVersion();

        int versionInfoVisibility;
        if (version != null) {
            binding.versionName.setText(version.getVersionName());
            VersionInfo versionInfo = version.getVersionInfo();
            if (versionInfo != null) {
                binding.versionInfo.setText(versionInfo.getInfoString());
                versionInfoVisibility = View.VISIBLE;
            } else versionInfoVisibility = View.GONE;

            new VersionIconUtils(version).start(binding.versionIcon);
            binding.managerProfileButton.setVisibility(View.VISIBLE);
        } else {
            binding.versionName.setText(R.string.version_no_versions);
            binding.managerProfileButton.setVisibility(View.GONE);
            versionInfoVisibility = View.GONE;
        }
        binding.versionInfo.setVisibility(versionInfoVisibility);
        refreshChips();
        refreshModStats(version);
    }

    private static int nextFpsStep(int current) {
        for (int step : FPS_STEPS) {
            if (step > current) return step;
        }
        return FPS_STEPS[0];
    }

    private String getRendererDisplayName(Version version) {
        String id = version.getRenderer();
        try {
            List<RendererInterface> renderers = Renderers.INSTANCE.getCompatibleRenderers(requireContext()).getSecond();
            for (RendererInterface renderer : renderers) {
                if (renderer.getUniqueIdentifier().equals(id)) return renderer.getRendererName();
            }
        } catch (Exception ignored) {
            // The renderer list is not ready yet, show the raw identifier instead
        }
        return id;
    }

    private String getControlsDisplayName(Version version) {
        String name = new File(version.getControl()).getName();
        return name.endsWith(".json") ? name.substring(0, name.length() - 5) : name;
    }

    private void refreshChips() {
        Version version = VersionsManager.INSTANCE.getCurrentVersion();
        int fps = AllSettings.getGameMaxFps().getValue();
        String fpsText = fps >= FPS_UNLIMITED ? getString(R.string.main_fps_unlimited) : String.valueOf(fps);
        binding.chipFps.setText(getString(R.string.main_chip_fps, fpsText));

        if (version == null) {
            binding.readyTitle.setText(R.string.main_select_version);
            binding.readySubtitle.setText(R.string.version_no_versions);
            binding.chipRenderer.setText(getString(R.string.main_chip_renderer, "-"));
            binding.chipControls.setText(getString(R.string.main_chip_controls, "-"));
            return;
        }

        String renderer = getRendererDisplayName(version);
        binding.readyTitle.setText(R.string.main_ready_to_play);
        binding.readySubtitle.setText(getString(R.string.main_ready_subtitle, version.getVersionName(), renderer));
        binding.chipRenderer.setText(getString(R.string.main_chip_renderer, renderer));
        binding.chipControls.setText(getString(R.string.main_chip_controls, getControlsDisplayName(version)));
    }

    private void refreshModStats(@Nullable Version version) {
        if (version == null) {
            binding.modStats.setText(R.string.main_mod_no_version);
            return;
        }
        int enabled = 0;
        int disabled = 0;
        File[] files = new File(version.getGameDir(), "mods").listFiles();
        if (files != null) {
            for (File file : files) {
                String name = file.getName();
                if (name.endsWith(ModUtils.DISABLE_JAR_FILE_SUFFIX)) disabled++;
                else if (name.endsWith(ModUtils.JAR_FILE_SUFFIX)) enabled++;
            }
        }
        binding.modStats.setText(getString(R.string.main_mod_stats, enabled, disabled));
    }

    private void openDownloadTab(int tab) {
        Bundle bundle = new Bundle();
        bundle.putInt(DownloadFragment.BUNDLE_TAB, tab);
        ZHTools.swapFragmentWithAnim(this, DownloadFragment.class, DownloadFragment.TAG, bundle);
    }

    private void openGuarded(Class<? extends androidx.fragment.app.Fragment> fragmentClass, String tag, boolean needsVersion) {
        if (isTaskRunning()) {
            Toast.makeText(requireContext(), R.string.version_manager_task_in_progress, Toast.LENGTH_SHORT).show();
            return;
        }
        if (needsVersion && VersionsManager.INSTANCE.getCurrentVersion() == null) {
            Toast.makeText(requireContext(), R.string.version_manager_no_installed_version, Toast.LENGTH_SHORT).show();
            return;
        }
        ZHTools.swapFragmentWithAnim(this, fragmentClass, tag, null);
    }

    private void openInstalledMods() {
        Version version = VersionsManager.INSTANCE.getCurrentVersion();
        if (version == null) {
            Toast.makeText(requireContext(), R.string.version_manager_no_installed_version, Toast.LENGTH_SHORT).show();
            return;
        }
        File modsDir = new File(version.getGameDir(), "mods");
        if (!modsDir.exists() && !modsDir.mkdirs()) {
            Toast.makeText(requireContext(), R.string.version_manager_no_installed_version, Toast.LENGTH_SHORT).show();
            return;
        }
        Bundle bundle = new Bundle();
        bundle.putString(ModsFragment.BUNDLE_ROOT_PATH, modsDir.getAbsolutePath());
        ZHTools.swapFragmentWithAnim(this, ModsFragment.class, ModsFragment.TAG, bundle);
    }

    @Subscribe()
    public void event(RefreshVersionsEvent event) {
        if (event.getMode() == END) {
            TaskExecutors.runInUIThread(this::refreshCurrentVersion);
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void event(AccountUpdateEvent event) {
        if (accountViewWrapper != null) accountViewWrapper.refreshAccountInfo();
    }

    @Override
    public void onStart() {
        super.onStart();
        EventBus.getDefault().register(this);
    }

    @Override
    public void onStop() {
        super.onStop();
        EventBus.getDefault().unregister(this);
    }

    private void runInstallerWithConfirmation(boolean isCustomArgs) {
        if (ProgressKeeper.getTaskCount() == 0)
            Tools.installMod(requireActivity(), isCustomArgs);
        else
            Toast.makeText(requireContext(), R.string.tasks_ongoing, Toast.LENGTH_LONG).show();
    }

    @Override
    public void slideIn(AnimPlayer animPlayer) {
        animPlayer.apply(new AnimPlayer.Entry(binding.launcherMenu, Animations.BounceInDown))
                .apply(new AnimPlayer.Entry(binding.playLayout, Animations.BounceInLeft))
                .apply(new AnimPlayer.Entry(binding.playButtonsLayout, Animations.BounceEnlarge));
    }

    @Override
    public void slideOut(AnimPlayer animPlayer) {
        animPlayer.apply(new AnimPlayer.Entry(binding.launcherMenu, Animations.FadeOutUp))
                .apply(new AnimPlayer.Entry(binding.playLayout, Animations.FadeOutRight))
                .apply(new AnimPlayer.Entry(binding.playButtonsLayout, Animations.BounceShrink));
    }
}
