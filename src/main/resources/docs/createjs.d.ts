// CreateJS（1.21.1 NeoForge + Create 6.0）ProbeJS 类型补充声明

declare namespace CreateJS {
    /** 调色板名称枚举 */
    type PaletteName =
        | 'standard'
        | 'blue'
        | 'green'
        | 'yellow'
        | 'red'
        | 'purple'
        | 'gray'
        | 'all_gray'
        | 'gray_and_blue'
        | 'gray_and_white'
        | 'gray_and_gold'
        | 'gray_and_red';

    /** 动力臂交互模式 */
    type ArmMode = 'both' | 'deposit_only' | 'take_only' | 'insert_only' | 'extract_only';

    /** 土豆炮渲染模式 */
    type PotatoRenderMode = 'billboard' | 'tumble' | 'toward_motion' | 'stuck_to_entity' | string;

    /** Create 加工概率输出输入形式（支持 "2x minecraft:iron_nugget @ 50%" 简写） */
    type ProcessingOutputInput =
        | any
        | string
        | { output: any; chance?: number | string }
        | { id: string; count?: number; chance?: number | string };

    interface TrainJS {
        readonly id: string;
        name: string;
        readonly speed: number;
        readonly derailed: boolean;
        readonly invalid: boolean;
        readonly fuelTicks: number;
        readonly carriageCount: number;
        readonly currentStationName: string | null;
        paused: boolean;
        addFuel(ticks: number): void;
        honk(): void;
        getRaw(): any;
    }

    interface StationJS {
        readonly id: string;
        readonly name: string;
        readonly pos: any | null;
        readonly dimension: string | null;
        readonly assembling: boolean;
        readonly presentTrain: TrainJS | null;
        readonly imminentTrain: TrainJS | null;
        getRaw(): any;
    }

    interface GoggleContext {
        readonly level: any;
        readonly pos: any;
        readonly state: any;
        readonly blockEntity: any | null;
        readonly blockEntityData: any;
        readonly wearingGoggles: boolean;
        readonly sneaking: boolean;
        readonly lines: any[];
        blankLine(): void;
        header(title: any): void;
        headerKey(translationKey: string): void;
        line(text: any): void;
        lineKey(translationKey: string, ...args: any[]): void;
        stat(labelKey: string, value: any): void;
    }

    interface FanTypeBuilder {
        priority(priority: number): this;
        catalystBlock(blockId: string): this;
        catalystTag(tagId: string): this;
        catalystFluid(fluidId: string): this;
        catalystFluidTag(tagId: string): this;
        catalystPredicate(predicate: (level: any, pos: any, state: any) => boolean): this;
        airFlowColor(rgb: number): this;
        airFlowAlpha(alpha: number): this;
        extraParticle(particleId: string, speedMultiplier: number): this;
        processingParticle(particleId: string): this;
        canProcess(callback: (stack: any, level: any) => boolean): this;
        process(callback: (stack: any, level: any) => any[] | null): this;
        affectEntity(callback: (entity: any, level: any) => void): this;
    }

    interface PotatoAmmoBuilder {
        items(items: string[]): this;
        item(itemOrTag: string): this;
        reloadTicks(ticks: number): this;
        damage(damage: number): this;
        split(split: number): this;
        knockback(knockback: number): this;
        drag(drag: number): this;
        velocityMultiplier(velocityMultiplier: number): this;
        gravityMultiplier(gravityMultiplier: number): this;
        soundPitch(soundPitch: number): this;
        sticky(sticky: boolean): this;
        dropStack(itemId: string, count: number): this;
        renderMode(mode: PotatoRenderMode): this;
        renderModeTowardMotion(spriteAngleOffset: number, spin: number): this;
        preEntityHit(actionType: string, extraFields?: Record<string, any>): this;
        onEntityHit(actionType: string, extraFields?: Record<string, any>): this;
        onBlockHit(actionType: string, extraFields?: Record<string, any>): this;
    }

    interface ArmPointBuilder {
        priority(priority: number): this;
        block(blockId: string): this;
        predicate(predicate: (level: any, pos: any, state: any) => boolean): this;
        mode(mode: ArmMode): this;
        interactionOffset(x: number, y: number, z: number): this;
    }

    interface MovementCheckBuilder {
        preventMovement(predicate: any): void;
        allowMovement(predicate: any): void;
        customMovable(check: (state: any, level: any, pos: any) => boolean): void;
        makeBrittle(predicate: any): void;
        makeSticky(predicate: any): void;
        customAttached(check: (state: any, level: any, pos: any, direction: any) => boolean): void;
        makeNecessary(predicate: any): void;
        makeNotSupportive(predicate: any): void;
    }

    interface MovementBuilder {
        onStartMoving(callback: (context: any) => void): this;
        onStopMoving(callback: (context: any) => void): this;
        onVisitNewPosition(callback: (context: any, pos: any) => void): this;
    }

    interface DisplaySourceBuilder {
        forBlock(blockId: string): this;
        forBlockEntity(blockEntityTypeId: string): this;
        provideLines(provider: (context: any, stats: any) => any): this;
    }

    interface DisplayTargetBuilder {
        forBlock(blockId: string): this;
        forBlockEntity(blockEntityTypeId: string): this;
        dimensions(maxRows: number, maxColumns: number): this;
        acceptLines(callback: (line: number, lines: any[], context: any) => void): this;
    }
}

/** 配方概率输出工具（同时绑定为 CreateProcessingOutput） */
declare const CreateItem: {
    of(stack: any, chance?: number): any;
    chance(stack: any, chance: number): any;
};

declare const CreateProcessingOutput: typeof CreateItem;

/** 配方显式流体成分工具 */
declare const CreateFluid: {
    of(fluidOrStack: any, amount?: number): any;
    tag(tagId: string, amount: number): any;
    tagIngredient(tagId: string): any;
};

/** Create 6.0 高级物流工具 */
declare const CreateLogistics: {
    isPackage(stack: any): boolean;
    createPackage(items: any[], address?: string, packageItemId?: string): any;
    getPackageContents(box: any): any[];
    getPackageAddress(box: any): string;
    setPackageAddress(box: any, address: string | null): any;
    clearPackageAddress(box: any): any;
    matchAddress(boxAddress: string, pattern: string): boolean;
    matchPackageAddress(box: any, pattern: string): boolean;
    getNetwork(networkUuid: string): any | null;
    getAllNetworkIds(): string[];
    getNetworkStock(networkUuid: string, stack: any): number;
    getNetworkSummary(networkUuid: string, accurate?: boolean): Array<{ item: any; count: number }>;
    broadcastRequest(networkUuid: string, items: any[], address: string): boolean;
};

/** Create 列车与车站全局查询工具 */
declare const CreateRailways: {
    getTrains(): CreateJS.TrainJS[];
    getTrain(uuid: string): CreateJS.TrainJS | null;
    findTrainsByName(name: string): CreateJS.TrainJS[];
    getStations(): CreateJS.StationJS[];
    findStation(stationName: string): CreateJS.StationJS | null;
};

/** CreateJS 统一事件组（按脚本阶段自动匹配 startup / server / client） */
declare const CreateEvents: {
    // 阶段 1：原版兼容启动期事件
    boilerHeatHandler(handler: (event: {
        readonly PASSIVE_HEAT: number;
        readonly NO_HEAT: number;
        add(block: any, onUpdate: (block: any) => number): void;
        addAdvanced(predicate: any, onUpdate: (block: any) => number): void;
        addPassive(block: any): void;
        addConstant(block: any, heat: number): void;
    }) => void): void;

    pipeFluidEffect(handler: (event: {
        add(fluidIngredient: any, callback: (level: any, area: any, fluid: any) => void): void;
        addTag(tagId: string, callback: (level: any, area: any, fluid: any) => void): void;
    }) => void): void;

    spoutHandler(handler: (event: {
        add(id: string, predicate: any, callback: (block: any, fluid: any, simulate: boolean) => number): void;
        addByBlockEntity(blockEntityTypeId: string, callback: (block: any, fluid: any, simulate: boolean) => number): void;
    }) => void): void;

    // 阶段 2：Create 6.0 官方注册表、数据映射与原生事件
    fanProcessing(handler: (event: {
        create(id: string): CreateJS.FanTypeBuilder;
    }) => void): void;

    fanProcessingRules(handler: (event: {
        add(fanTypeId: string, input: any, outputs: any[]): void;
        addSingle(fanTypeId: string, input: any, output: any): void;
    }) => void): void;

    stress(handler: (event: {
        setImpact(blockId: string, impact: number): void;
        setCapacity(blockId: string, capacity: number): void;
        setGeneratorRpm(blockId: string, rpm: number, mayGenerateLess?: boolean): void;
        removeImpact(blockId: string): void;
        removeCapacity(blockId: string): void;
    }) => void): void;

    blazeBurnerFuel(handler: (event: {
        addRegular(itemOrTag: string, burnTimeTicks: number): void;
        addSuperheated(itemOrTag: string, burnTimeTicks: number): void;
        removeRegular(itemOrTag: string): void;
        removeSuperheated(itemOrTag: string): void;
        replaceAllRegular(replace: boolean): void;
        replaceAllSuperheated(replace: boolean): void;
    }) => void): void;

    potatoAmmo(handler: (event: {
        create(id: string): CreateJS.PotatoAmmoBuilder;
    }) => void): void;

    armInteraction(handler: (event: {
        create(id: string): CreateJS.ArmPointBuilder;
    }) => void): void;

    contraptionBehaviour(handler: (event: {
        movementCheck(consumer: (checks: CreateJS.MovementCheckBuilder) => void): void;
        movement(blockId: string, consumer: (builder: CreateJS.MovementBuilder) => void): void;
        movingInteraction(
            blockId: string,
            onInteract: ((player: any, hand: any, contraption: any, localPos: any) => boolean) | null,
            onCollide?: ((entity: any, contraption: any, localPos: any) => void) | null
        ): void;
        mountedDispense(itemId: string, callback: (stack: any, context: any, pos: any) => any): void;
    }) => void): void;

    pipeFluidFlow(handler: (event: {
        readonly level: any;
        readonly pos: any;
        readonly block: any;
        readonly firstFluid: any;
        readonly secondFluid: any;
        readonly firstFluidId: string;
        readonly secondFluidId: string;
        resultState: any | null;
        matches(fluidA: string, fluidB: string): boolean;
        setResultBlock(blockId: string | null): void;
        clearResult(): void;
    }) => void): void;

    pipeFluidSpill(handler: (event: {
        readonly level: any;
        readonly pos: any;
        readonly block: any;
        readonly worldFluid: any;
        readonly pipeFluid: any;
        readonly worldFluidId: string;
        readonly pipeFluidId: string;
        resultState: any | null;
        matches(worldFluidId: string, pipeFluidId: string): boolean;
        setResultBlock(blockId: string | null): void;
        clearResult(): void;
    }) => void): void;

    displayLink(handler: (event: {
        createSource(id: string): CreateJS.DisplaySourceBuilder;
        createTarget(id: string): CreateJS.DisplayTargetBuilder;
    }) => void): void;

    schematic(handler: (event: {
        safeNbt(blockEntityTypeId: string, callback: (blockEntity: any, tag: any, registries: any) => void): void;
        blockRequirement(blockId: string, callback: (state: any, blockEntity: any | null) => any[]): void;
        blockEntityRequirement(blockEntityTypeId: string, callback: (blockEntity: any, state: any) => any[]): void;
        entityRequirement(entityTypeId: string, callback: (entity: any) => any[]): void;
        stateFilter(blockId: string, callback: (blockEntity: any | null, state: any) => any): void;
    }) => void): void;

    portalTrack(handler: (event: {
        addPortal(portalBlockId: string, firstDimensionId: string, secondDimensionId: string): void;
        addCustom(portalBlockId: string, finder: (level: any, inboundTrack: any) => any | null): void;
    }) => void): void;

    // 阶段 3：高级物流、列车与机器离散运行时事件
    unpackingHandler(handler: (event: {
        register(blockId: string, callback: (level: any, pos: any, state: any, side: any, items: any[], orderContext: any | null, simulate: boolean) => boolean): void;
    }) => void): void;

    inventoryIdentifier(handler: (event: {
        register(blockId: string, finder: (level: any, state: any, face: any) => any | null): void;
        registerSingle(blockId: string): void;
    }) => void): void;

    itemAttribute(handler: (event: {
        register(id: string, predicateOrTranslationKey: any, predicate?: (stack: any, level: any) => boolean): void;
    }) => void): void;

    packagerSend(handler: (event: {
        readonly packager: any;
        readonly level: any | null;
        readonly pos: any;
        readonly block: any | null;
        readonly packageStack: any;
        readonly fromRequestQueue: boolean;
        address: string;
        readonly contents: any[];
        cancel(): void;
    }) => void): void;

    packagerUnpack(handler: (event: {
        readonly packager: any;
        readonly level: any | null;
        readonly pos: any;
        readonly block: any | null;
        readonly packageStack: any;
        readonly address: string;
        readonly contents: any[];
        cancel(): void;
    }) => void): void;

    frogportTransfer(handler: (event: {
        readonly frogport: any;
        readonly level: any | null;
        readonly pos: any;
        readonly block: any | null;
        readonly packageStack: any;
        readonly deposit: boolean;
        readonly pickup: boolean;
        readonly portAddressFilter: string;
        readonly packageAddress: string;
        readonly contents: any[];
    }) => void): void;

    trackGraphMerge(handler: (event: {
        readonly graphMergedInto: any;
        readonly graphMergedFrom: any;
        readonly mergedIntoId: string;
        readonly mergedFromId: string;
    }) => void): void;

    trainArrive(handler: (event: {
        readonly train: CreateJS.TrainJS;
        readonly station: CreateJS.StationJS;
        readonly stationName: string;
    }) => void): void;

    trainDepart(handler: (event: {
        readonly train: CreateJS.TrainJS;
        readonly station: CreateJS.StationJS | null;
        readonly stationName: string;
    }) => void): void;

    trainDerail(handler: (event: {
        readonly train: CreateJS.TrainJS;
    }) => void): void;

    basinRecipeComplete(handler: (event: {
        readonly operator: any;
        readonly basin: any;
        readonly recipe: any;
        readonly before: boolean;
        readonly after: boolean;
        readonly level: any | null;
        readonly pos: any;
        readonly block: any | null;
        cancel(): void;
    }) => void): void;

    deployerActivate(handler: (event: {
        readonly deployer: any;
        readonly level: any | null;
        readonly pos: any;
        readonly targetPos: any;
        readonly facing: any;
        readonly targetBlock: any | null;
        readonly heldItem: any;
        readonly mode: string;
        readonly fakePlayer: any | null;
        cancel(): void;
    }) => void): void;

    spoutFill(handler: (event: {
        readonly spout: any;
        readonly level: any | null;
        readonly pos: any;
        readonly targetPos: any;
        readonly targetBlock: any | null;
        readonly fluid: any;
        readonly targetItem: any;
        readonly blockFill: boolean;
        readonly itemFill: boolean;
        cancel(): void;
    }) => void): void;

    contraptionAssemble(handler: (event: {
        readonly contraption: any;
        readonly level: any;
        readonly anchorPos: any;
        readonly contraptionType: string;
        readonly blockCount: number;
        cancelReason: string | null;
        containsBlock(blockId: string): boolean;
        getUniqueBlockIds(): string[];
        cancel(reason?: string): void;
    }) => void): void;

    contraptionDisassemble(handler: (event: {
        readonly entity: any;
        readonly contraption: any;
        readonly level: any;
        readonly pos: any;
        readonly contraptionType: string;
        readonly blockCount: number;
    }) => void): void;

    // 阶段 4：客户端调色板 Tooltip 与护目镜悬停面板
    tooltip(handler: (event: {
        describe(itemId: string, palette?: CreateJS.PaletteName): void;
        useKey(itemId: string, translationKey: string, palette?: CreateJS.PaletteName): void;
        referKey(itemId: string, targetItemId: string, palette?: CreateJS.PaletteName): void;
        modify(itemId: string, callback: (stack: any, lines: any[], flag: any) => void): void;
    }) => void): void;

    goggleTooltip(handler: (event: {
        forBlock(blockId: string, callback: (ctx: CreateJS.GoggleContext) => void): void;
        forBlockAlways(blockId: string, callback: (ctx: CreateJS.GoggleContext) => void): void;
        forBlockEntity(blockEntityTypeId: string, callback: (ctx: CreateJS.GoggleContext) => void): void;
        forBlockEntityAlways(blockEntityTypeId: string, callback: (ctx: CreateJS.GoggleContext) => void): void;
    }) => void): void;
};
