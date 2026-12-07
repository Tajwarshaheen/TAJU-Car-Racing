import React, { useState } from 'react';
import { Coins, Flag, Gift, Trophy } from 'lucide-react';
import {
  RacingGridBackground,
  ScreenTopBar,
  useAmbientMenuPhase,
} from '../components/RacingComponents';
import { MissionsEngine } from '../data/progression';
import { Colors, hexWithAlpha } from '../theme/colors';
import {
  GameUiState,
  achievementFraction,
  canClaimAchievement,
  canClaimDailyLoginToday,
  canClaimMission,
  isMissionCompleted,
  missionFraction,
  nextDailyLoginDayIndex,
} from '../types/racing';

interface MissionsScreenProps {
  uiState: GameUiState;
  onClaimDailyLogin: () => void;
  onClaimMission: (missionId: string, isWeekly: boolean) => void;
  onClaimAchievement: (achievementId: string) => void;
  onBackClick: () => void;
}

export const MissionsScreen: React.FC<MissionsScreenProps> = ({
  uiState,
  onClaimDailyLogin,
  onClaimMission,
  onClaimAchievement,
  onBackClick,
}) => {
  const today = MissionsEngine.currentEpochDay();
  const canClaimDaily = canClaimDailyLoginToday(uiState.dailyLoginState, today);
  const nextDay = nextDailyLoginDayIndex(uiState.dailyLoginState, today);
  const ambientPhase = useAmbientMenuPhase(true);

  const [selectedTab, setSelectedTab] = useState<'DAILY' | 'WEEKLY' | 'ACHIEVEMENTS'>('DAILY');

  const tabs: Array<{ id: 'DAILY' | 'WEEKLY' | 'ACHIEVEMENTS'; label: string }> = [
    { id: 'DAILY', label: 'DAILY MISSIONS' },
    { id: 'WEEKLY', label: 'WEEKLY CHALLENGES' },
    { id: 'ACHIEVEMENTS', label: 'ACHIEVEMENTS' },
  ];

  return (
    <RacingGridBackground ambientPhase={ambientPhase} className="min-h-screen">
      <div className="w-full max-w-[1160px] mx-auto h-full flex flex-col px-4 sm:px-5 py-2.5 overflow-hidden">
        {/* Header */}
        <div className="flex items-center gap-3">
          <div className="flex-1 min-w-0">
            <ScreenTopBar
              title="MISSIONS & REWARDS"
              subtitle="DAILY • WEEKLY • ACHIEVEMENTS"
              onBackClick={onBackClick}
              backTestId="missions_back_button"
            />
          </div>
          <div
            className="h-12 px-3.5 rounded-[13px] border flex items-center gap-1.5 shrink-0"
            style={{
              backgroundColor: Colors.CarbonPanel,
              borderColor: hexWithAlpha(Colors.CoinGold, 0.6),
            }}
          >
            <Coins size={16} style={{ color: Colors.CoinGold }} />
            <span className="font-orbitron font-bold text-sm" style={{ color: Colors.CoinGold }}>
              {uiState.coins.toLocaleString('en-US')}
            </span>
          </div>
        </div>

        {/* 7-Day Daily Login Reward Strip */}
        <div
          className="mt-2 rounded-[17px] border px-3 py-2 flex flex-wrap sm:flex-nowrap items-center gap-2.5 shrink-0"
          style={{
            backgroundColor: Colors.CarbonPanel,
            borderColor: canClaimDaily ? hexWithAlpha(Colors.CoinGold, 0.85) : Colors.MetallicRim,
            boxShadow: canClaimDaily
              ? `0 8px 20px ${hexWithAlpha(Colors.CoinGold, 0.25)}`
              : undefined,
          }}
        >
          <Gift size={22} style={{ color: Colors.CoinGold }} className="shrink-0" />
          <div className="flex-1 min-w-[200px] flex gap-1.5 overflow-x-auto pb-0.5">
            {[1, 2, 3, 4, 5, 6, 7].map((day) => {
              const reward = MissionsEngine.DAILY_LOGIN_REWARDS[day - 1];
              const claimed =
                (!canClaimDaily && day <= uiState.dailyLoginState.streakDay) ||
                (canClaimDaily &&
                  uiState.dailyLoginState.lastClaimEpochDay === today - 1 &&
                  day <= uiState.dailyLoginState.streakDay);
              const isTodayNext = canClaimDaily && day === nextDay;

              return (
                <div
                  key={day}
                  className="shrink-0 rounded-[10px] border px-2.5 py-1 text-center"
                  style={{
                    backgroundColor: isTodayNext
                      ? hexWithAlpha(Colors.CoinGold, 0.22)
                      : claimed
                        ? hexWithAlpha(Colors.EmeraldCheck, 0.16)
                        : Colors.CarbonElevated,
                    borderColor: isTodayNext
                      ? Colors.CoinGold
                      : claimed
                        ? Colors.EmeraldCheck
                        : Colors.CarbonStroke,
                  }}
                >
                  <div className="font-rajdhani font-semibold text-[9px]" style={{ color: Colors.SteelMist }}>
                    DAY {day}
                  </div>
                  <div
                    className="font-orbitron font-bold text-[10px]"
                    style={{ color: claimed ? Colors.EmeraldCheck : Colors.CoinGold }}
                  >
                    {claimed ? 'DONE' : `+${reward}c`}
                  </div>
                </div>
              );
            })}
          </div>

          <button
            type="button"
            data-testid="claim_daily_login_button"
            disabled={!canClaimDaily}
            onClick={onClaimDailyLogin}
            className="h-11 px-4 rounded-xl font-orbitron font-extrabold text-[11px] shrink-0 cursor-pointer disabled:cursor-not-allowed"
            style={{
              backgroundColor: canClaimDaily ? Colors.CoinGold : Colors.CarbonElevated,
              color: canClaimDaily ? Colors.CarbonVoid : Colors.SteelMist,
            }}
          >
            {canClaimDaily ? `CLAIM DAY ${nextDay}` : 'CLAIMED TODAY'}
          </button>
        </div>

        {/* Category Tabs */}
        <div className="mt-2.5 flex flex-wrap gap-2 shrink-0">
          {tabs.map((tab) => {
            const selected = selectedTab === tab.id;
            return (
              <button
                key={tab.id}
                type="button"
                data-testid={`missions_tab_${tab.id.toLowerCase()}`}
                onClick={() => setSelectedTab(tab.id)}
                className="h-11 px-4 rounded-xl border font-orbitron font-bold text-[11px] transition-colors cursor-pointer"
                style={{
                  backgroundColor: selected ? Colors.RacingRed : Colors.CarbonPanel,
                  borderColor: selected ? Colors.RacingRedBright : Colors.CarbonStroke,
                  color: selected ? Colors.PureWhite : Colors.SteelMist,
                }}
              >
                {tab.label}
              </button>
            );
          })}
        </div>

        {/* Missions / Challenges / Achievements List */}
        <div className="mt-2.5 flex-1 min-h-0 overflow-y-auto space-y-2 pr-0.5">
          {selectedTab === 'DAILY' &&
            uiState.dailyMissions.map((mission) => (
              <MissionProgressCard
                key={mission.id}
                title={mission.title}
                description={mission.description}
                progressText={`${mission.progress} / ${mission.target}`}
                fraction={missionFraction(mission)}
                rewardCoins={mission.rewardCoins}
                isCompleted={isMissionCompleted(mission)}
                isClaimed={mission.isClaimed}
                canClaim={canClaimMission(mission)}
                testId={`claim_mission_${mission.id}`}
                onClaim={() => onClaimMission(mission.id, false)}
              />
            ))}

          {selectedTab === 'WEEKLY' &&
            uiState.weeklyChallenges.map((challenge) => (
              <MissionProgressCard
                key={challenge.id}
                title={challenge.title}
                description={challenge.description}
                progressText={`${challenge.progress} / ${challenge.target}`}
                fraction={missionFraction(challenge)}
                rewardCoins={challenge.rewardCoins}
                isCompleted={isMissionCompleted(challenge)}
                isClaimed={challenge.isClaimed}
                canClaim={canClaimMission(challenge)}
                testId={`claim_weekly_${challenge.id}`}
                onClaim={() => onClaimMission(challenge.id, true)}
              />
            ))}

          {selectedTab === 'ACHIEVEMENTS' &&
            uiState.achievements.map((ach) => (
              <MissionProgressCard
                key={ach.id}
                title={ach.title}
                description={ach.description}
                progressText={`${ach.progress} / ${ach.target}`}
                fraction={achievementFraction(ach)}
                rewardCoins={ach.rewardCoins}
                isCompleted={ach.isUnlocked}
                isClaimed={ach.isClaimed}
                canClaim={canClaimAchievement(ach)}
                testId={`claim_achievement_${ach.id}`}
                onClaim={() => onClaimAchievement(ach.id)}
              />
            ))}
        </div>
      </div>
    </RacingGridBackground>
  );
};

const MissionProgressCard: React.FC<{
  title: string;
  description: string;
  progressText: string;
  fraction: number;
  rewardCoins: number;
  isCompleted: boolean;
  isClaimed: boolean;
  canClaim: boolean;
  testId: string;
  onClaim: () => void;
}> = ({
  title,
  description,
  progressText,
  fraction,
  rewardCoins,
  isCompleted,
  isClaimed,
  canClaim,
  testId,
  onClaim,
}) => {
  const barColor = isCompleted ? Colors.EmeraldCheck : Colors.TelemetryCyan;
  const clamped = Math.max(0, Math.min(1, fraction));

  return (
    <div
      className="w-full rounded-[15px] border px-3.5 py-2.5 flex items-center gap-3"
      style={{
        backgroundColor: Colors.CarbonPanel,
        borderColor: canClaim
          ? Colors.CoinGold
          : isClaimed
            ? hexWithAlpha(Colors.EmeraldCheck, 0.65)
            : Colors.MetallicRim,
      }}
    >
      {isCompleted ? (
        <Trophy
          size={22}
          style={{ color: isClaimed ? Colors.EmeraldCheck : Colors.CoinGold }}
          className="shrink-0"
        />
      ) : (
        <Flag size={22} style={{ color: Colors.TelemetryCyan }} className="shrink-0" />
      )}

      <div className="min-w-0 flex-1">
        <div className="flex items-center justify-between gap-2">
          <div className="font-orbitron font-bold text-sm text-white truncate">{title}</div>
          <div
            className="font-orbitron font-bold text-xs shrink-0"
            style={{ color: isCompleted ? Colors.EmeraldCheck : Colors.TelemetryCyan }}
          >
            {progressText}
          </div>
        </div>
        <div className="font-inter text-[11px] mt-0.5" style={{ color: Colors.SteelMist }}>
          {description}
        </div>
        <div
          className="mt-1.5 w-full h-[7px] rounded-full overflow-hidden border"
          style={{ backgroundColor: Colors.CarbonVoid, borderColor: Colors.CarbonStroke }}
        >
          <div
            className="h-full rounded-full transition-all duration-300"
            style={{
              width: `${clamped * 100}%`,
              background: `linear-gradient(90deg, ${hexWithAlpha(barColor, 0.7)}, ${barColor}, rgba(255,255,255,0.8))`,
            }}
          />
        </div>
      </div>

      <button
        type="button"
        data-testid={testId}
        disabled={!canClaim}
        onClick={onClaim}
        className="h-11 px-3.5 rounded-[11px] font-orbitron font-bold text-[11px] shrink-0 cursor-pointer disabled:cursor-not-allowed"
        style={{
          backgroundColor: canClaim ? Colors.CoinGold : Colors.CarbonElevated,
          color: canClaim
            ? Colors.CarbonVoid
            : isClaimed
              ? Colors.EmeraldCheck
              : Colors.SteelMist,
        }}
      >
        {isClaimed ? 'CLAIMED' : canClaim ? `CLAIM +${rewardCoins}c` : `+${rewardCoins}c`}
      </button>
    </div>
  );
};
