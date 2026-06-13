local exists=redis.call('exists', KEYS[1])
if exists == 1 then
    redis.call('del', KEYS[1])
    return 1
else
    return 0
end