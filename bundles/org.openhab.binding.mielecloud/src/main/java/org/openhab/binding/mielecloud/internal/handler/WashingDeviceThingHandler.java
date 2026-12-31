/*
 * Copyright (c) 2010-2026 Contributors to the openHAB project
 *
 * See the NOTICE file(s) distributed with this work for additional
 * information.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://eclipse.org
 *
 * SPDX-License-Identifier: EPL-2.0
 */
package org.openhab.binding.mielecloud.internal.handler;

import static org.openhab.binding.mielecloud.internal.MieleCloudBindingConstants.Channels.*;

import java.util.Objects;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import org.eclipse.jdt.annotation.NonNullByDefault;
import org.eclipse.jdt.annotation.Nullable;
import org.openhab.binding.mielecloud.internal.handler.channel.ActionsChannelState;
import org.openhab.binding.mielecloud.internal.handler.channel.DeviceChannelState;
import org.openhab.binding.mielecloud.internal.handler.channel.TransitionChannelState;
import org.openhab.core.library.types.QuantityType;
import org.openhab.core.library.unit.Units;
import org.openhab.core.thing.Thing;
import org.openhab.core.types.State;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * ThingHandler implementation for the Miele washing devices.
 *
 * @author Roland Edelhoff - Initial contribution
 * @author Björn Lange - Add channel state wrappers
 * @author Benjamin Bolte - Add info state channel and map signal flags from API
 * @author Björn Lange - Add elapsed time, current water and energy consumption channels
 */
@NonNullByDefault
public class WashingDeviceThingHandler extends AbstractMieleThingHandler {
    private final Logger logger = LoggerFactory.getLogger(WashingDeviceThingHandler.class);
    @Nullable
    private ScheduledFuture<?> fillingLevelsPollingJob;
    @Nullable
    private State lastOperationState;

    /**
     * Creates a new {@link WashingDeviceThingHandler}.
     *
     * @param thing The thing to handle.
     */
    public WashingDeviceThingHandler(Thing thing) {
        super(thing);
    }

    @Override
    public void initialize() {
        super.initialize();
        fillingLevelsPollingJob = scheduler.scheduleWithFixedDelay(this::pollFillingLevels, 15, 1800, TimeUnit.SECONDS);
    }

    @Override
    public void dispose() {
        ScheduledFuture<?> job = fillingLevelsPollingJob;
        if (job != null) {
            job.cancel(true);
            fillingLevelsPollingJob = null;
        }
        super.dispose();
    }

    private void pollFillingLevels() {
        try {
            getWebservice().fetchFillingLevels(getDeviceId()).ifPresent(levels -> {
                Integer twindos1 = levels.getTwindos1();
                if (twindos1 != null && twindos1 >= 0) {
                    updateState(channel(TWINDOS_1_LEVEL), new QuantityType<>(twindos1, Units.PERCENT));
                }

                Integer twindos2 = levels.getTwindos2();
                if (twindos2 != null && twindos2 >= 0) {
                    updateState(channel(TWINDOS_2_LEVEL), new QuantityType<>(twindos2, Units.PERCENT));
                }
            });
        } catch (Exception e) {
            logger.debug("Failed to poll filling levels for device {}: {}", getDeviceId(), e.getMessage());
        }
    }

    @Override
    protected void updateDeviceState(DeviceChannelState device) {
        State currentOperationState = device.getOperationStateRaw();
        if (!Objects.equals(lastOperationState, currentOperationState)) {
            lastOperationState = currentOperationState;
            scheduler.schedule(this::pollFillingLevels, 10, TimeUnit.SECONDS);
        }

        updateState(channel(SPINNING_SPEED), device.getSpinningSpeed());
        updateState(channel(SPINNING_SPEED_RAW), device.getSpinningSpeedRaw());
        updateState(channel(PROGRAM_ACTIVE), device.getProgramActive());
        updateState(channel(PROGRAM_ACTIVE_RAW), device.getProgramActiveRaw());
        updateState(channel(PROGRAM_PHASE), device.getProgramPhase());
        updateState(channel(PROGRAM_PHASE_RAW), device.getProgramPhaseRaw());
        updateState(channel(OPERATION_STATE), device.getOperationState());
        updateState(channel(OPERATION_STATE_RAW), currentOperationState);
        updateState(channel(PROGRAM_START_STOP), device.getProgramStartStop());
        updateState(channel(DELAYED_START_TIME), device.getDelayedStartTime());
        updateState(channel(PROGRAM_ELAPSED_TIME), device.getProgramElapsedTime());
        updateState(channel(TEMPERATURE_TARGET), device.getTemperatureTarget());
        updateState(channel(POWER_ON_OFF), device.getPowerOnOff());
        updateState(channel(ERROR_STATE), device.getErrorState());
        updateState(channel(INFO_STATE), device.getInfoState());
        updateState(channel(LIGHT_SWITCH), device.getLightSwitch());
        updateState(channel(DOOR_STATE), device.getDoorState());
        updateState(channel(WATER_CONSUMPTION_CURRENT), device.getCurrentWaterConsumption());
        updateState(channel(ENERGY_CONSUMPTION_CURRENT), device.getCurrentEnergyConsumption());
    }

    @Override
    protected void updateTransitionState(TransitionChannelState transition) {
        updateState(channel(PROGRAM_REMAINING_TIME), transition.getProgramRemainingTime());
        updateState(channel(PROGRAM_PROGRESS), transition.getProgramProgress());
        if (transition.hasFinishedChanged()) {
            updateState(channel(FINISH_STATE), transition.getFinishState());
            scheduler.schedule(this::pollFillingLevels, 10, TimeUnit.SECONDS);
        }
    }

    @Override
    protected void updateActionState(ActionsChannelState actions) {
        updateState(channel(REMOTE_CONTROL_CAN_BE_STARTED), actions.getRemoteControlCanBeStarted());
        updateState(channel(REMOTE_CONTROL_CAN_BE_STOPPED), actions.getRemoteControlCanBeStopped());
        updateState(channel(REMOTE_CONTROL_CAN_BE_SWITCHED_ON), actions.getRemoteControlCanBeSwitchedOn());
        updateState(channel(REMOTE_CONTROL_CAN_BE_SWITCHED_OFF), actions.getRemoteControlCanBeSwitchedOff());
        updateState(channel(LIGHT_CAN_BE_CONTROLLED), actions.getLightCanBeControlled());
    }
}
