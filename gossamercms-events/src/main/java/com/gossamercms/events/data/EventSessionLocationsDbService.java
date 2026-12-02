package com.gossamercms.events.data;

import com.gossamercms.events.dtos.EventSessionLocationDto;
import com.gossamercms.events.models.EventSessionLocation;
import com.gossamercms.mvc.annotations.ModuleDbService;
import com.gossamercms.mvc.data.BaseDbService;
import com.gossamercms.mvc.data.DataSourceManager;

@ModuleDbService
public class EventSessionLocationsDbService extends BaseDbService<EventSessionLocation, EventSessionLocationDto> {

    public EventSessionLocationsDbService(DataSourceManager ds) {
        super(EventSessionLocation.class, EventSessionLocationDto.class, ds);
    }

    @Override
    protected EventSessionLocation mapToEntity(EventSessionLocationDto dto) {
        return dto.toEntity();
    }

    @Override
    protected EventSessionLocationDto mapToDto(EventSessionLocation entity) {
        return entity.toDto();
    }

    @Override
    protected EventSessionLocationDto removeExcludedFields(EventSessionLocationDto dto) {
        return dto;
    }


}
