package com.example.famous_camera;

/** Stable mission IDs preserve the existing inventory and completion records. */
public final class MissionDefinition {
    // ROCK_HEAT is retained for Android's saved v106 mission state.
    public enum Kind { FIRE_FIGHT, FLAME_SIGNALS, BRIDGE, WATER_LEVEL, ICE_MAZE, RIVER_RESCUE, WILDFIRE, HEAT_CONTROL, FOREST_SEARCH, ROCK_HEAT }
    public static final String FIRE_WATER="fire_water", FIRE_FIRE="fire_fire", FIRE_FOREST="fire_forest";
    public final String id, region, title, speciesId, description, controls, resourceLabel;
    public final Kind kind;
    public final int seconds;
    public final boolean needsAdc;
    private MissionDefinition(String region,String skill,Kind kind,String title,String description,String controls,String resource,int seconds,boolean adc){
        id=region+"_"+skill;this.region=region;this.kind=kind;this.title=title;this.description=description;this.controls=controls;resourceLabel=resource;this.seconds=seconds;needsAdc=adc;
        speciesId="water".equals(skill)?MonsterCatalog.WATER:"fire".equals(skill)?MonsterCatalog.FIRE:MonsterCatalog.FOREST;
    }
    private static final MissionDefinition[] ALL={
        new MissionDefinition("fire","water",Kind.FIRE_FIGHT,"화재 진압","번지는 불 3곳을 제한된 물로 진압하세요. 적정 수압이 효율적입니다.","UP/DN 대상 · LT/RT 조준 · 손잡이 수압 · CE 분사 ON/OFF","물",60,true),
        new MissionDefinition("fire","fire",Kind.FLAME_SIGNALS,"불꽃 신호 맞추기","파이리와 함께 불꽃이 켜진 신호대를 맞춰 화산 통로를 여세요. 틀려도 같은 신호를 다시 누를 수 있어요.","← 왼쪽 · ↑ 가운데 · → 오른쪽 방향 버튼","",40,false),
        new MissionDefinition("fire","forest",Kind.BRIDGE,"대피로 만들기","대피 지점을 선택하고 방향과 덩굴 길이를 맞춰 연결하세요. 실패하면 자원을 소모합니다.","UP/DN 대피 지점 · LT/RT 조준 · 손잡이 길이 · CE 연결","덩굴",60,true),
        new MissionDefinition("water","water",Kind.WATER_LEVEL,"침수 수문 조절","변하는 유입량에 맞춰 수위를 40~60%로 12초 연속 유지하세요.","손잡이 수문 개방률 · CE 수문 열기/닫기","안전 유지",65,true),
        new MissionDefinition("water","fire",Kind.ICE_MAZE,"얼어붙은 수로 녹이기","얼음으로 막힌 미로를 지나 출구까지 수로를 복구하세요. 벽은 녹일 수 없습니다.","방향 버튼 이동/바라보기 · 손잡이 화력 · CE 앞 얼음 녹이기","에너지",65,true),
        new MissionDefinition("water","forest",Kind.RIVER_RESCUE,"물에 빠진 대상 구조","물살을 따라 움직이는 3마리를 덩굴로 구조하세요. 방향과 사거리를 맞추세요.","UP/DN 대상 · LT/RT 조준 · 손잡이 사거리 · CE 발사","덩굴",60,true),
        new MissionDefinition("forest","water",Kind.WILDFIRE,"산불 방화선 만들기","불이 주변 칸으로 퍼집니다. 숲을 적셔 오른쪽 마을에 불이 닿지 않게 18초간 막으세요.","방향 버튼 칸 이동 · 손잡이 수압 · CE 방화선 설치","물",50,true),
        new MissionDefinition("forest","fire",Kind.HEAT_CONTROL,"쓰러진 나무 제거","나무를 태우되 온도를 55~75에 유지하세요. 위험 온도가 오래 지속되면 실패합니다.","손잡이 화력 · CE 가열 ON/OFF","에너지",65,true),
        new MissionDefinition("forest","forest",Kind.FOREST_SEARCH,"길 잃은 몬스터 찾기","안개 낀 숲을 탐색해 숨겨진 몬스터 3마리를 구하세요. LED가 많을수록 가까운 위치입니다.","방향 버튼 이동 · CE 현재 칸 구조 · LED 거리 힌트","구조",65,false)
    };
    String successCondition() {
        switch (kind) {
            case WATER_LEVEL: return "수위를 40~60%로 12초 연속 유지하세요.";
            case FLAME_SIGNALS: return "불꽃 신호를 세 번 맞춰 통로를 여세요.";
            case FOREST_SEARCH: return "숲에서 숨은 몬스터 3마리를 모두 찾아 CE로 구조하세요.";
            case FIRE_FIGHT: return "화재 3곳의 불을 모두 진압하세요.";
            case BRIDGE: return "덩굴로 대피로를 연결해 주민을 대피소까지 이동시키세요.";
            case ICE_MAZE: return "얼음을 녹여 출구까지 이동하세요.";
            case RIVER_RESCUE: return "물살을 따라 움직이는 3마리를 모두 구조하세요.";
            case WILDFIRE: return "오른쪽 마을에 불이 닿지 않도록 18초 버티세요.";
            case HEAT_CONTROL: return "온도를 55~75로 유지하며 나무 3개를 제거하세요.";
            default: throw new AssertionError(kind);
        }
    }

    public static MissionDefinition fromId(String id){for(MissionDefinition m:ALL)if(m.id.equals(id))return m;throw new IllegalArgumentException("Unknown mission: "+id);}
    public static String[] idsForRegion(String region){return new String[]{region+"_water",region+"_fire",region+"_forest"};}
    public static String regionName(String region){return "water".equals(region)?"물 지역":"forest".equals(region)?"숲 지역":"불 지역";}
}
