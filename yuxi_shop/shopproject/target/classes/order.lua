---@diagnostic disable: undefined-global
local order_id = ARGV[1]
local user_id = ARGV[2]
local coupon_id = ARGV[3]
local stock_key = "stock:" .. coupon_id
local order_key = "order:" .. coupon_id
local stock = redis.call('get', stock_key)
if (stock == false or tonumber(stock) <= 0) then
    return 1
end
if (redis.call('sismember', order_key, user_id) == 1) then
    return 2
end
redis.call('decr', stock_key)
redis.call('sadd', order_key, user_id)
redis.call('xadd', 'stream.order', '*', 'coupon_id', coupon_id, 'user_id', user_id, 'order_id', order_id)
return 0




