package de.waterdu.aquagyms.file;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.atlantis.file.auto.AtlantisConfig;
import de.waterdu.atlantis.file.datatypes.Configuration;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AtlantisConfig(modID = AquaGyms.MODID, path = "lang.json", lang = true)
public class Messages implements Configuration {

    public String prefixNeutral = "&0[&#@55FFFF-00AAAAAquaGyms&#000000]&7 ";
    public String prefixPositive = "&0[&#@55FFFF-00AAAAAquaGyms&#000000]&a ";
    public String prefixNegative = "&0[&#@55FFFF-00AAAAAquaGyms&#000000]&c ";

    public String noPermission = "You don't have permission!";
    public String invalidArgs = "Invalid args! Use '/aquagyms help' for help.";
    public String notAPlayer = "Only players can use this command!";
    public String notALeader = "You must have a role in a Gym or Elite Four to use this command!";
    public String gymDoesntExist = "%1 Gym does not exist!";
    public String gymAlreadyExists = "%1 Gym already exists!";
    public String e4DoesntExist = "%1 Elite Four does not exist!";
    public String e4AlreadyExists = "%1 Elite Four already exists!";
    public String noSuchCategory = "No such category exists!";
    public String invalidWeight = "Invalid weight value!";
    public String invalidDifficulty = "%1 is not a valid difficulty!";
    public String invalidDifficulty2 = "%1 is not a valid difficulty for this Gym!";
    public String invalidStage = "%1 is not a valid Elite Four stage!";
    public String notOnline = "%1 doesn't exist!";
    public String notEditing = "You aren't editing a value at the moment!";
    public String invalidValue = "Invalid value!";

    public String backText = "< Back";
    public String nextText = "Next >";

    public String none = "None";
    public String any = "Any";
    public String hour = "hour";
    public String hours = "hours";
    public String minute = "minute";
    public String minutes = "minutes";
    public String typesWord = "Types";
    public String categoryWord = "Category";
    public String difficultyWord = "Difficulty";
    public String weightWord = "Weight";
    public String dimensionWord = "Dimension";
    public String permanentNPCs = "Permanent NPCs";
    public String npcLeaders = "NPC Leaders";
    public String virtualTeams = "Virtual Teams";
    public String yes = "Yes";
    public String no = "No";

    public String gymName = "%1 Gym";
    public String e4Name = "%1 Elite Four";

    public String npc = "NPC";

    public String saveFiles = "Saved files.";
    public String reloadFiles = "Reloaded files.";
    public String importPastes = "Imported all PokePastes found.";

    public String clausesList = "Battle clauses: &f%1";

    public String cancelChallenge = "Your challenge to the %1 has been cancelled.";
    public String teamNeedsChanging = "Your team requires modification! %1";
    public String acceptChallenge = "&b%1&7 of &b%22&7 has accepted your challenge!";
    public String acceptChallengeG = "Leader %1";
    public String acceptChallengeE4 = "Elite Four %1";
    public String acceptChallengeC = "Champion %1";
    public String challengeAccepted = "Challenge accepted!";
    public String challenger = "&7Challenger: &f%1";
    public String venue = "&7Venue: &f%1";
    public String waitingForTeam1 = "Awaiting challenger to confirm their team.";
    public String waitingForTeam2 = "You may alter your team with '/aquagyms manage'.";
    public String noChallenges = "You have no challenges which can be accepted at this time!";
    public String challenges = "Challenge Queue";

    public String createGym = "Created %1 Gym!";
    public String createE4 = "Created %1 Elite Four!";
    public String deleteGym = "Deleted %1 Gym!";
    public String deleteE4 = "Deleted %1 Elite Four!";
    public String removeCooldowns = "Removed cooldowns from %1!";
    public String takeGymBadge = "Taken the %1&a from %2!";
    public String takeGymBadgeMissing = "%1 doesn't have the %2&c!";
    public String giveGymBadge = "Given the %1&a to %2!";
    public String giveGymBadgeMissing = "%2 already has the %1&c!";

    public String addGymLeader = "%1 is now a Leader of %2 Gym!";
    public String alreadyGymLeader = "%1 is already a Leader of %2 Gym.";
    public String removeGymLeader = "%1 is no longer a Leader of %2 Gym!";
    public String removeAll = "%1 is no longer a Leader of any Gym!";
    public String notGymLeader = "%1 is not a Leader of %2 Gym.";
    public String addE4Leader = "%1 is now Elite Four %2 of %3 Elite Four!";
    public String addE4LeaderChampion = "%1 is now the Champion of the %2 Elite Four!";
    public String alreadyE4Leader = "%1 is already an Elite Four of the %2 Elite Four.";
    public String removeE4Leader = "%1 is no longer the Elite Four %2 of the %3 Elite Four!";
    public String removeE4LeaderChampion = "%1 is no longer the Champion of the %2 Elite Four!";
    public String notE4Leader = "%1 is not an Elite Four of the %2 Elite Four.";
    public String invalidUrl = "%1 is not a valid PokePaste URL.";
    public String setTeam = "Set %1's team!";
    public String setTeamSpecific = "Set %1's team!";

    public String endBattleFailure1 = "You cannot end Gym/Elite Four battles as the challenger!";
    public String endBattleFailure2 = "Your opponent just tried to end the battle with '/endbattle'.";
    public String endBattleLose = "You lost the battle due to using '/endbattle'!";

    public String commandBlock = "You cannot run commands as the Gym Leader!";

    public String demotedGymMessage = "&7You are no longer a Leader of the %1 Gym.";
    public String demotedE4Message = "&7You are no longer an Elite Four of the %1 Elite Four.";
    public String demotedChampMessage = "&7You are no longer the Champion of the %1 Elite Four.";

    public String npcRewards = "NPC Rewards";
    public String playerRewards = "Player Rewards";

    public String rewardsDistributed = "&7Rewards have been given out to Gym Leaders and Elite Four members based on performance!";
    public String alreadyDefeatedGym = "&7You have already defeated this Gym!";
    public String alreadyDefeatedSpecific = "&7You have already defeated the %1&7!";

    public String teamNotSuitable = "&7Your team is no longer suitable! %1";
    public String teamErrored = "&7Your team failed to swap in, try different Pokémon!";
    public String teamNotSuitable2 = "&7Your is not suitable! %1";
    public String teamNotSuitableC = "&7Your challenger doesn't have a valid team!";
    public String teamNotSuitableL = "&7Your opponent doesn't have a valid team! You have been re-added to the queue.";
    public String battleCooldown = "&7You have recently fought against the %1&c! Time remaining: %2";
    public String battleRequirements = "&7You do not have the badge requirements to battle the %1&c!";
    public String questRequirementsErr = "&7You have not completed the quests required to battle the %1&c!";
    public String battleFeeCantAfford = "&7You don't have $%1 for the battle fee!";
    public String battleFee = "&7You paid a fee of $%1.";
    public String battleFeePaid = "&7You collected a fee of $%1!";
    public String inE4Challenge = "&7You are already challenging another Elite Four!";
    public String wrongE4MemberFuture = "&7You can't fight this Elite Four member yet!";
    public String wrongE4MemberPast = "&7You've already defeated this Elite Four member!";
    public String battleMustQueue = "&7Please use '/aquagyms' in order to fight this NPC.";
    public String battleStart = "&6You are now battling &b%1&6 of the %2&6!";
    public String battleStartL = "&6You are now battling &b%1&6!";
    public String battleErrorL = "&cSomething ended this battle. This fight has not been scored.";
    public String battleErrorC = "&cSomething ended this battle. This fight has not been scored. You may immediately rechallenge this leader.";
    public String occupiedArenaC = "&cThe arena you were due to fight in has become occupied, you have been re-added to the queue.";
    public String occupiedArenaL = "&cThe arena your challenger was due to fight in has become occupied.";
    public String cancelledChallenge = "&cYour challenger has cancelled the challenge.";
    public String cancelledChallengeByLeader = "&c%1 has cancelled your challenge to them for %2.";
    public String removedFromQueue = "&c%1 has removed you from the queue for %2.";
    public String challenge = "&dYou have been challenged by %1 for %2&d!";
    public String challengeAcceptedResponse = "%1&7 of &b%2&7 has accepted your challenge!";

    public String battleVictoryO = "&b%1&6 has defeated &b%2&6 of the " + "%3&6!";
    public String battleVictoryC = "You have defeated &b%1&6 of the " + "%2&6!";
    public String battleDefeatL = "You have lost against the challenger &b%1&c!";
    public String battleVictoryL = "You have defeated the challenger &b%1&6!";
    public String battleDefeatC = "You have lost against &b%1&c of the " + "%2&c!";
    public String battleDrawC = "You have drawn against &b%1&7 of the " + "%2&7!";
    public String battleDrawL = "You have drawn against the challenger &b%1&7!";

    public String onWarp = "Warped to %1&7.";
    public String onSpectate = "Spectating %1&7.";

    public String badgeRequirements = "Badge Requirements:";
    public String questRequirements = "Quest Requirements:";
    public String difficulty = "Difficulty: ";
    public String givenBy = "Given By: ";
    public String obtained = "Obtained: ";
    public String teamUsed = "";

    public String noPokemon = "No Pokémon";
    public String heldItem = "Held Item: &f%1";
    public String ability = "Ability: &f%1";
    public String nature = "Nature: &f%1";
    public String ivs = "IVs: ";
    public String evs = "EVs: ";
    public String moves = "Moves: ";
    public String shiny = "Shiny";
    public String level = "Level %1";

    public String allowanceViolation = "You are allowed %1 of the following Pokémon: %2";
    public String evolutionViolation = "Clause violation: Illegal evolution";
    public String clauseViolation = "Clause violation: %1";
    public String moveViolation = "Banned move: %1";
    public String abilityViolation = "Banned ability: %1";
    public String heldItemViolation = "Banned held item: %1";
    public String itemViolation = "Banned item: %1";
    public String potionViolation = "Too many potions: %1";
    public String levelViolation = "Too high level: %1";
    public String minLevelViolation = "Minimum level %1";

    public String gym = "Gym";
    public String leader = "Leader";
    public String eliteFour = "Elite Four";
    public String champion = "Champion";
    public String gyms = "Gyms";
    public String leaders = "Leaders";
    public String eliteFours = "Elite Fours";
    public String champions = "Champions";

    public String normal = "Normal";
    public String fire = "Fire";
    public String water = "Water";
    public String electric = "Electric";
    public String grass = "Grass";
    public String ice = "Ice";
    public String fighting = "Fighting";
    public String poison = "Poison";
    public String ground = "Ground";
    public String flying = "Flying";
    public String psychic = "Psychic";
    public String bug = "Bug";
    public String rock = "Rock";
    public String ghost = "Ghost";
    public String dragon = "Dragon";
    public String dark = "Dark";
    public String steel = "Steel";
    public String fairy = "Fairy";

    public String promotedLeader1 = "You are now a Leader of the %1 Gym!";
    public String promotedLeader2 = "Please use '/aquagyms leaderhelp' for more information!";
    public String promotedE4Leader = "You are now an Elite Four of the %1 Elite Four!";
    public String promotedChampLeader = "You are now the Champion of the %1 Elite Four!";

    public String badgeAdded = "You have been awarded the %1&6 from the %2&6!";
    public String badgeAddedDuplicate = "You have been awarded the %1&7 from the %2&7, but you already have it.";
    public String badgeRemoved = "You have been stripped of the %1&c from the %2&c.";

    public String e4ChallengeBegin = "You are now challenging the %1&7! Use '/aquagyms' again to begin.";
    public String e4ChallengeBeginB1 = "Use '/aquagyms' again to begin!";
    public String e4ChallengeBeginB2 = "Use '/aquagyms' to view details!";
    public String e4ChallengeContinueB1 = "Use '/aquagyms' to continue your Elite Four challenge!";
    public String e4ChallengeContinueB2 = "Use '/aquagyms' to view details about your Elite Four challenge!";
    public String e4ChallengeCheckpoint = "You can continue from the %1 Elite Four member due to passing a checkpoint.";
    public String e4ChallengeDefeat = "You have been defeated by the %1&c!";

    public String fightingE4Message = "";
    public String defeatedE4Message = "";
    public String fightingChampionMessage = "";
    public String defeatedChampionMessage = "";

    public String prevPage = "Prev Page";
    public String nextPage = "Next Page";
    public String owned = "(Owned)";
    public String notOwned = "(Not Owned)";
    public String goneOffline = "Your target has gone offline!";
    public String giveBadgesUI = "Give Badges - %1";
    public String takeBadgesUI = "Take Badges - %1";
    public String gymsOpen = "Gym Open";
    public String gymsClosed = "Gym Closed";
    public String gymsOpenDesc = "Click to close this gym";
    public String gymsClosedDesc = "Click to open this gym";
    public String gymsAllOpenClosed = "Toggle All Gyms";
    public String gymsAllOpenDesc = "Click to open all gyms";
    public String gymsAllClosedDesc = "Shift click to close all gyms";
    public String spamKick = "Kicked for excessive AquaGyms open/close!";
    public String openGyms = "&b%1&7 has opened the %2!";
    public String closeGyms = "&b%1&7 has closed the %2!";
    public String openGymsAll = "&b%1&7 has opened their gyms!";
    public String closeGymsAll = "&b%1&7 has closed their gyms!";
    public String management = "Management";
    public String saveTeam = "Save Team";
    public String saveTeamChampError = "&cChampions cannot edit their teams";
    public String saveTeamLockedError = "&cYour team is locked in by an administrator";
    public String saveTeamEmptyError = "&cYou have no Pokémon selected";
    public String saveTeamOK = "&7This will update your team for %1";
    public String typing = "&7Typing: ";
    public String selectTeam = "Select Team";
    public String viewTeam = "%1%2 %3 Team";
    public String alreadyDefeated = "Already Defeated";
    public String alreadyDefeatedE4 = "&cYou have already beaten this Elite Four!";
    public String challengeWord = "Challenge";
    public String joinQueue = "Join Queue";
    public String cooldown = "&cCooldown";
    public String difficultyCycle = "Click to cycle difficulty";
    public String warpE4 = "Warp to Elite Four";
    public String warpE4Badges = "&cYou don't have the Badges required to warp here!";
    public String warpE4Cant = "&cYou can't warp here!";
    public String warpGym = "Warp to Gym";
    public String spectateGym = "Spectate Gym";
    public String warpGymBadges = "&cYou don't have the Badges required to warp here!";
    public String warpGymCant = "&cYou can't warp here!";
    public String showE4s = "Show Elite Fours";
    public String showGyms = "Show Gyms";
    public String categories = "Show Categories";
    public String e4sUI = "%1 Elite Fours - Page %2";
    public String forfeit = "Forfeit";
    public String versus = "Versus: ";
    public String playerBattle = "&ePlayer Battle";
    public String npcBattle = "&eNPC Battle";
    public String cannotQueueGym1 = "&7Cannot queue for this Gym";
    public String cannotQueueE41 = "&7Cannot queue for this Elite Four";
    public String cannotQueueGym2 = "&7You will have to find it in the world!";
    public String cannotQueueE42 = "&7You will have to find it in the world!";
    public String noE4Online = "&cNo Elite Four online";
    public String noChampOnline = "&cNo Champion online";
    public String checkpoints = "Checkpoints";
    public String noCheckpoints = "&cNo checkpoints!";
    public String joinedQueue = "You have joined the queue for the %1 of %2&7 - %3&7!";
    public String joinedQueueError = "Failed to join the queue! %1";
    public String joinedQueue2 = "You have joined the queue for the %1&7!";
    public String joinedQueueError2 = "Failed to join the queue! %1";
    public String mainUI = "AquaGyms";
    public String queueUI = "Your Queue";
    public String gymsUI = "%1 Gyms - Page %2";
    public String leaderName = "Leader %1";
    public String available = "&9Available";
    public String inBattle = "&8In Battle";
    public String unavailable = "&8Unavailable";
    public String offline = "&8Offline";
    public String areLeader = "You are a Leader of this Gym";
    public String leaderEdit = "Click to edit this Gym's team";
    public String noLeaders = "No Leaders online";
    public String gymLeaders = "%1 Leaders";
    public String startBattle = "Start Battle";
    public String startBattleDesc = "&7This will begin the battle immediately";
    public String startBattleError = "&cYou have no Pokémon selected";
    public String forfeitDesc = "&7You will have to rejoin the queue to battle again";
    public String forfeitL = "%1 has forfeited their challenge while choosing a team.";
    public String forfeitC = "You have forfeited your challenge.";
    public String badgesUI = "Badges - %1";
    public String back = "Go Back";
    public String leaveQueue = "&cLeave Queue";
    public String withdrawChallenge = "&cWithdraw Challenge";
    public String leftQueue = "You have left the queue.";
    public String withdrawnChallenge = "You have withdrawn your challenge.";
    public String withdrawnChallengeL = "Your challenger has withdrawn their challenge.";
    public String queuing = "Queuing";
    public String challengeSent = "Challenge Sent";
    
    public String scoreboardName = "&bOpen Gyms";
    public String championPrefix = "&e[&6Champion&e]";
    public String championSuffix = "";

    public String dateTimeFormat = "dd/MM/yy HH:mm";

    public String open = "Open";
    public String closed = "Closed";

    public String teleport = "You are being teleported now!";

    public String timeoutC = "You took too long, challenge cancelled!";
    public String timeoutL = "The challenger took too long to choose their team, challenge cancelled!";

    public String goBack = "Go Back";
    public String notInBattle = "You're not in a Gym or Elite Four battle!";
    public String invalidBattle = "Your current battle isn't a Gym or Elite Four one!";
    public String disqualify = "You have disqualified %1.";
    public String disqualified = "%1 has disqualified you from this battle!";

    public String st = "st";
    public String nd = "nd";
    public String rd = "rd";
    public String th = "th";

    public String inQueue = "%1 in queue";

    public String inChallenger = "Challenger";

    public String noChallenger = "No Challenger";

    public String acceptChallengeButton = "Click to accept challenge";
    public String declineChallengeButton = "Shift click to cancel";

    public String challengeChallengerButton = "Click to challenge immediately";
    public String kickFromQueueButton = "Shift click to remove from queue";

    public String facility = "%1 %2";
    public String leaderJoin = "&e%1&7, of the %2&7, has joined!";
    public String leaderJoinMultiple = "&e%1&7, of multiple Gyms, has joined!";
    public String configNoPerms = "&4No Permission";

    public String notChallengingE4 = "You aren't currently challenging an Elite Four!";
    public String setE4Pos = "Set your Elite Four challenge index to %1.";

    public String invalidSpecies = "%1 isn't a valid species!";
    public String formList = "Forms of %1: %2";
}
