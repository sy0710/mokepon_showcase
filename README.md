# Mokepon 回合制游戏

Mokepon 是 SWEN20003 的 Java / JavaFX 课程项目。玩家可以选择角色、在地图上探索、拾取道具，并与敌人进行回合制战斗。

- [GameSession.java](src/main/java/au/edu/unimelb/swen/oop/mokepon/GameSession.java) 管理地图探索、背包和跨战斗的进度。
- [Battle.java](src/main/java/au/edu/unimelb/swen/oop/mokepon/Battle.java) 管理单场战斗的回合、结果和日志。
- [Skill.java](src/main/java/au/edu/unimelb/swen/oop/mokepon/Skill.java) 统一技能检查与能量扣减，具体效果由各技能实现。

本仓库用于展示游戏的 Java 源码。完整运行需要课程的构建配置、游戏数据和素材。项目基于课程提供的模板，开发过程中使用了 AI 辅助。
