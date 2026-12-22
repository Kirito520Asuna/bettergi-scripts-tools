package com.cloud_guest.result.page;

import com.cloud_guest.result.Result;
import com.github.pagehelper.PageInfo;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @Author yan
 * @Date 2025/5/18 14:17:01
 * @Description
 */
public interface AbsPage {
    /**
     * 通用返回
     *
     * @param list
     * @param pageNumber
     * @param pageSize
     * @param total
     * @param <T>
     * @return
     */
    default <T> Result<ResultPage<T>> result(List<T> list, long pageNumber, long pageSize, long total) {
        return Result.ok(resultPage(list, pageNumber, pageSize, total));
    }

    /**
     * 通用返回
     *
     * @param list
     * @param pageNumber
     * @param pageSize
     * @param total
     * @param <T>
     * @return
     */
    default <T> ResultPage<T> resultPage(List<T> list, long pageNumber, long pageSize, long total) {
        long tempPages = total / pageSize;
        long pages = total % pageSize > 0 ? tempPages : tempPages + 1;
        return ResultPage.<T>builder()
                .list(list)
                .pageSize(pageSize)
                .pageNumber(pageNumber)
                .pages(pages)
                .total(total)
                .build();
    }

    /**
     * pagehelper分页插件分页转换
     *
     * @param list
     * @param <T>
     * @return
     */
    default <T> ResultPage<T> listToPage(List<T> list) {
        PageInfo<T> pageInfo = new PageInfo<>(list);
        return ResultPage.<T>builder()
                .list(pageInfo.getList())
                .pageSize(pageInfo.getPageSize())
                .pageNumber(pageInfo.getPageNum())
                .pages(pageInfo.getPages())
                .total(pageInfo.getTotal()).build();
    }

    /**
     * 分页转换
     * @param list
     * @param convert
     * @return
     * @param <S>
     * @param <T>
     */
    default <S,T> ResultPage<T> listToPage(List<S> list,Function<S,T> convert) {
        ResultPage<S> page = listToPage(list);
        List<T> pageList = page.getList().stream().map(convert).collect(Collectors.toList());
        return ResultPage.<T>builder()
                .list(pageList)
                .pageSize(page.getPageSize())
                .pageNumber(page.getPageNumber())
                .pages(page.getPages())
                .total(page.getTotal()).build();
    }

    //
//    /**
//     * mybatis-plus 分页转化为通用分页
//     * @param iPage
//     * @return
//     * @param <T>
//     */
//    public static <T> ResultPage<T> ipageToPage(IPage<T> iPage){
//        long pages = iPage.getPages();
//        List<T> list = iPage.getRecords();
//        long total = iPage.getTotal();
//        long pageSize = iPage.getSize();
//        long pageNumber = iPage.getCurrent();
//        ResultPage<T> resultPage = new ResultPage<>(list, pageSize, pageNumber, pages, total);
//        return resultPage;
//    }

    /**
     * 分页转换
     * @param page
     * @param convert
     * @return
     * @param <S>
     * @param <T>
     */
    default <S,T> ResultPage<T> pageConvert(ResultPage<S> page, Function<S,T> convert) {
        return ResultPage.<T>builder()
                .list(page.getList().stream().map(convert).collect(Collectors.toList()))
                .pageSize(page.getPageSize())
                .pageNumber(page.getPageNumber())
                .pages(page.getPages())
                .total(page.getTotal())
                .build();
    }

    /**
     * 分页转换
     * @param page
     * @param list
     * @return
     * @param <S>
     * @param <T>
     */
    default <S,T> ResultPage<T> pageToVoPage(ResultPage<S> page, List<T> list) {
        return ResultPage.<T>builder()
                .list(list)
                .pageSize(page.getPageSize())
                .pageNumber(page.getPageNumber())
                .pages(page.getPages())
                .total(page.getTotal())
                .build();
    }

}
